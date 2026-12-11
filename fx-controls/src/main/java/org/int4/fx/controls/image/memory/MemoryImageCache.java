package org.int4.fx.controls.image.memory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.image.Image;

import org.int4.fx.controls.image.cache.ImageCache;
import org.int4.fx.controls.image.cache.ImageRequest;
import org.int4.fx.controls.image.cache.ImageState;
import org.int4.fx.controls.image.source.DecodingImageSource;
import org.int4.fx.controls.image.source.ImageKey;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;
import org.int4.fx.controls.image.source.ImmediateImageSource;
import org.int4.fx.controls.image.source.PlaceholderImageSource;

/**
 * An in-memory image cache that keeps decoded images per source and target
 * size.
 * <p>
 * The cache returns the smallest cached image that covers the requested target
 * size, or the largest available image as a temporary image while the request
 * for the exact target size is being decoded. Concurrent requests for the same
 * source and target size share one decode.
 */
public final class MemoryImageCache implements ImageCache {
  private static final long DEFAULT_MAX_BYTES = 256L * 1024 * 1024;
  private static final MemoryImageCache SHARED = new MemoryImageCache();

  private final Object lock = new Object();
  private final Executor executor;
  private final Consumer<Runnable> notifier;
  private final long maxBytes;
  private final Map<ImageKey, Map<ImageSize, Slot>> slots = new HashMap<>();
  private final Map<RequestKey, Request> inFlight = new HashMap<>();
  private final LinkedHashMap<SlotKey, Slot> lru = new LinkedHashMap<>(16, 0.75f, true);

  private long usedBytes;

  /**
   * Creates a cache that decodes on virtual threads, notifies listeners on the
   * JavaFX application thread, and keeps at most 256 MiB of decoded images.
   */
  @SuppressWarnings("resource")
  public MemoryImageCache() {
    this(Executors.newVirtualThreadPerTaskExecutor(), MemoryImageCache::runOnFxThread, DEFAULT_MAX_BYTES);
  }

  /**
   * Creates a cache with the given executor and notifier.
   *
   * @param executor the executor used for decoding, cannot be {@code null}
   * @param notifier a notifier used to deliver state updates, cannot be {@code null}
   */
  public MemoryImageCache(Executor executor, Consumer<Runnable> notifier) {
    this(executor, notifier, DEFAULT_MAX_BYTES);
  }

  /**
   * Creates a cache with the given executor, notifier, and maximum size.
   *
   * @param executor the executor used for decoding, cannot be {@code null}
   * @param notifier a notifier used to deliver state updates, cannot be {@code null}
   * @param maxBytes the maximum approximate number of bytes to keep, must not be negative
   * @throws NullPointerException when {@code executor} or {@code notifier} is {@code null}
   * @throws IllegalArgumentException when {@code maxBytes} is negative
   */
  public MemoryImageCache(Executor executor, Consumer<Runnable> notifier, long maxBytes) {
    this.executor = Objects.requireNonNull(executor, "executor");
    this.notifier = Objects.requireNonNull(notifier, "notifier");

    if(maxBytes < 0) {
      throw new IllegalArgumentException("maxBytes cannot be negative: " + maxBytes);
    }

    this.maxBytes = maxBytes;
  }

  /**
   * Returns the shared cache instance.
   *
   * @return the shared cache, never {@code null}
   */
  public static MemoryImageCache shared() {
    return SHARED;
  }

  @Override
  public ImageRequest request(ImageSource source, ImageSize target, Consumer<ImageState> listener) {
    Objects.requireNonNull(source, "source");
    Objects.requireNonNull(target, "target");
    Objects.requireNonNull(listener, "listener");

    if(source instanceof PlaceholderImageSource) {
      return new CompletedRequest(new ImageState.Placeholder());
    }

    ImageSize effectiveTarget = target.fitWithin(source.size());
    ImageState best;

    synchronized(lock) {
      best = bestLocked(source, effectiveTarget);
    }

    if(best instanceof ImageState.Ready) {
      return new CompletedRequest(best);
    }

    if(source instanceof ImmediateImageSource immediate) {
      Image image = ImageSupport.requireAvailable(source, immediate.image());

      return new CompletedRequest(new ImageState.Ready(image));
    }

    DecodingImageSource decodable = (DecodingImageSource)source;
    Request requestToStart = null;
    Ticket ticket;

    synchronized(lock) {
      best = bestLocked(source, effectiveTarget);

      if(best instanceof ImageState.Ready) {
        return new CompletedRequest(best);
      }

      ticket = new Ticket(listener, best);

      RequestKey requestKey = new RequestKey(source.key(), effectiveTarget);
      Request request = inFlight.get(requestKey);

      if(request == null) {
        request = new Request(requestKey, decodable, effectiveTarget);
        inFlight.put(requestKey, request);
        requestToStart = request;
      }

      request.tickets.add(ticket);
      ticket.request = request;
    }

    if(requestToStart != null) {
      Request request = requestToStart;

      try {
        executor.execute(() -> decode(request));
      }
      catch(RuntimeException e) {
        return failToStart(ticket, request, e);
      }
    }

    return ticket;
  }

  private ImageRequest failToStart(Ticket ticket, Request request, RuntimeException cause) {
    ImageState.Failed failed = new ImageState.Failed(new IOException("Unable to schedule image decode", cause));
    List<Ticket> others;

    synchronized(lock) {
      request.cancelled = true;
      request.tickets.remove(ticket);
      inFlight.remove(request.key, request);
      others = List.copyOf(request.tickets);
    }

    for(Ticket other : others) {
      notify(other, failed);
    }

    return new CompletedRequest(failed);
  }

  private void decode(Request request) {
    synchronized(lock) {
      if(request.cancelled) {
        inFlight.remove(request.key, request);

        return;
      }
    }

    Image image;
    boolean completed = false;

    try {
      image = ImageSupport.requireFinished(request.source, request.target, request.source.decode(request.target.width(), request.target.height()));
      completed = true;
    }
    catch(IOException e) {
      completeFailed(request, e);

      return;
    }
    finally {
      if(!completed) {
        synchronized(lock) {
          inFlight.remove(request.key, request);
        }
      }
    }

    ImageState.Ready state = new ImageState.Ready(image);
    List<Ticket> tickets;

    synchronized(lock) {
      if(request.cancelled) {
        inFlight.remove(request.key, request);

        return;
      }

      ImageSize actual = new ImageSize((int)Math.round(image.getWidth()), (int)Math.round(image.getHeight()));
      Slot slot = new Slot(request.key.key(), request.target, actual, image, estimateBytes(actual));
      Map<ImageSize, Slot> byTarget = slots.computeIfAbsent(request.key.key(), key -> new HashMap<>());
      Slot previous = byTarget.put(request.target, slot);

      if(previous != null) {
        lru.remove(new SlotKey(previous.key, previous.target));
        usedBytes -= previous.bytes;
      }

      lru.put(new SlotKey(slot.key, slot.target), slot);
      usedBytes += slot.bytes;

      evictLocked();
      inFlight.remove(request.key);
      tickets = List.copyOf(request.tickets);
    }

    for(Ticket ticket : tickets) {
      notify(ticket, state);
    }
  }

  private void completeFailed(Request request, IOException cause) {
    List<Ticket> tickets;

    synchronized(lock) {
      inFlight.remove(request.key, request);
      tickets = List.copyOf(request.tickets);
    }

    ImageState.Failed state = new ImageState.Failed(cause);

    for(Ticket ticket : tickets) {
      notify(ticket, state);
    }
  }

  private void notify(Ticket ticket, ImageState state) {
    synchronized(lock) {
      if(ticket.released) {
        return;
      }
    }

    notifier.accept(() -> {
      synchronized(lock) {
        if(ticket.released) {
          return;
        }
      }

      try {
        ticket.listener.accept(state);
      }
      catch(Exception e) {
        reportException(e);
      }
    });
  }

  private static void reportException(Exception exception) {
    Thread thread = Thread.currentThread();

    thread.getUncaughtExceptionHandler().uncaughtException(thread, exception);
  }

  private ImageState bestLocked(ImageSource source, ImageSize target) {
    Map<ImageSize, Slot> byTarget = slots.get(source.key());

    if(byTarget == null || byTarget.isEmpty()) {
      return new ImageState.Placeholder();
    }

    Slot exact = byTarget.get(target);

    if(exact != null) {
      touch(exact);

      return new ImageState.Ready(exact.image);
    }

    Slot ceiling = null;
    Slot floor = null;

    for(Slot slot : byTarget.values()) {
      touch(slot);

      if(slot.actual.covers(target)) {
        if(ceiling == null || slot.actual.area() < ceiling.actual.area()) {
          ceiling = slot;
        }
      }
      else if(floor == null || slot.actual.area() > floor.actual.area()) {
        floor = slot;
      }
    }

    if(ceiling != null) {
      return new ImageState.Ready(ceiling.image);
    }

    if(floor != null) {
      return new ImageState.Temporary(floor.image);
    }

    return new ImageState.Placeholder();
  }

  private void touch(Slot slot) {
    lru.get(new SlotKey(slot.key, slot.target));
  }

  private void evictLocked() {
    while(usedBytes > maxBytes && !lru.isEmpty()) {
      Iterator<Map.Entry<SlotKey, Slot>> iterator = lru.entrySet().iterator();
      Slot slot = iterator.next().getValue();

      iterator.remove();

      Map<ImageSize, Slot> byTarget = slots.get(slot.key);

      if(byTarget != null) {
        byTarget.remove(slot.target);

        if(byTarget.isEmpty()) {
          slots.remove(slot.key);
        }
      }

      usedBytes -= slot.bytes;
    }
  }

  private static long estimateBytes(ImageSize size) {
    return 4L * size.width() * size.height();
  }

  private static void runOnFxThread(Runnable runnable) {
    if(Platform.isFxApplicationThread()) {
      runnable.run();
    }
    else {
      Platform.runLater(runnable);
    }
  }

  private record RequestKey(ImageKey key, ImageSize target) {}

  private record SlotKey(ImageKey key, ImageSize target) {}

  private record Slot(ImageKey key, ImageSize target, ImageSize actual, Image image, long bytes) {}

  private static final class Request {
    private final RequestKey key;
    private final DecodingImageSource source;
    private final ImageSize target;
    private final List<Ticket> tickets = new ArrayList<>();

    private boolean cancelled;

    private Request(RequestKey key, DecodingImageSource source, ImageSize target) {
      this.key = key;
      this.source = source;
      this.target = target;
    }
  }

  private final class Ticket implements ImageRequest {
    private final Consumer<ImageState> listener;
    private final ImageState initialState;

    private Request request;
    private boolean released;

    private Ticket(Consumer<ImageState> listener, ImageState initialState) {
      this.listener = listener;
      this.initialState = initialState;
    }

    @Override
    public ImageState initialState() {
      return initialState;
    }

    @Override
    public void unsubscribe() {
      synchronized(lock) {
        if(released) {
          return;
        }

        released = true;

        if(request != null) {
          request.tickets.remove(this);

          if(request.tickets.isEmpty()) {
            request.cancelled = true;
            inFlight.remove(request.key, request);
          }

          request = null;
        }
      }
    }
  }

  private record CompletedRequest(ImageState initialState) implements ImageRequest {
    @Override
    public void unsubscribe() {
    }
  }
}
