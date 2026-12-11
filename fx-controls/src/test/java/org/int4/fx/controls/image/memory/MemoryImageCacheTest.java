package org.int4.fx.controls.image.memory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.int4.fx.controls.image.cache.ImageRequest;
import org.int4.fx.controls.image.cache.ImageState;
import org.int4.fx.controls.image.source.ImageKey;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImmediateImageSource;
import org.int4.fx.controls.image.source.PlaceholderImageSource;
import org.int4.fx.controls.image.testsupport.ImageTestSupport;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.image;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.unfinishedImage;

class MemoryImageCacheTest {
  @Test
  void decodesOnRequestAndCachesResult() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    List<ImageState> states = new ArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(100, 100), states::add);

    assertThat(request.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(states).isEmpty();
    assertThat(executor.size()).isEqualTo(1);

    executor.runAll();

    assertThat(states).hasSize(1);
    assertThat(states.get(0)).isInstanceOf(ImageState.Ready.class);
    assertThat(source.decodeCount()).isEqualTo(1);

    request.unsubscribe();
  }

  @Test
  void returnsFloorAsTemporaryWhileResolvingLargerTarget() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    ImageRequest small = cache.request(source, new ImageSize(100, 100), state -> {});

    executor.runAll();

    List<ImageState> states = new ArrayList<>();
    ImageRequest large = cache.request(source, new ImageSize(300, 300), states::add);

    assertThat(large.initialState()).isInstanceOf(ImageState.Temporary.class);
    assertThat(states).isEmpty();
    assertThat(executor.size()).isEqualTo(1);

    executor.runAll();

    assertThat(states).hasSize(1);
    assertThat(states.get(0)).isInstanceOf(ImageState.Ready.class);
    assertThat(source.decodeCount()).isEqualTo(2);

    small.unsubscribe();
    large.unsubscribe();
  }

  @Test
  void reusesLargerCachedImageWithoutDecoding() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    ImageRequest first = cache.request(source, new ImageSize(200, 200), state -> {});

    executor.runAll();

    List<ImageState> states = new ArrayList<>();
    ImageRequest second = cache.request(source, new ImageSize(100, 100), states::add);

    assertThat(second.initialState()).isInstanceOf(ImageState.Ready.class);
    assertThat(states).isEmpty();
    assertThat(executor.size()).isZero();
    assertThat(source.decodeCount()).isEqualTo(1);

    first.unsubscribe();
    second.unsubscribe();
  }

  @Test
  void dedupesConcurrentRequestsForSameTarget() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    List<ImageState> firstStates = new ArrayList<>();
    List<ImageState> secondStates = new ArrayList<>();
    ImageRequest first = cache.request(source, new ImageSize(100, 100), firstStates::add);
    ImageRequest second = cache.request(source, new ImageSize(100, 100), secondStates::add);

    assertThat(first.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(second.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(firstStates).isEmpty();
    assertThat(secondStates).isEmpty();
    assertThat(executor.size()).isEqualTo(1);

    executor.runAll();

    assertThat(firstStates).hasSize(1);
    assertThat(secondStates).hasSize(1);
    assertThat(firstStates.get(0)).isInstanceOf(ImageState.Ready.class);
    assertThat(secondStates.get(0)).isInstanceOf(ImageState.Ready.class);
    assertThat(source.decodeCount()).isEqualTo(1);

    first.unsubscribe();
    second.unsubscribe();
  }

  @Test
  void reportsIOExceptionAsFailed() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> {
      throw new IOException("no data");
    });

    List<ImageState> states = new ArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(100, 100), states::add);

    executor.runAll();

    assertThat(states).hasSize(1);
    assertThat(states.get(0)).isInstanceOf(ImageState.Failed.class);
    assertThat(((ImageState.Failed)states.get(0)).cause()).hasMessage("no data");

    request.unsubscribe();
  }

  @Test
  void listenerExceptionDoesNotAffectOtherListeners() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    List<Throwable> uncaught = new ArrayList<>();
    Thread.UncaughtExceptionHandler oldHandler = Thread.currentThread().getUncaughtExceptionHandler();

    Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) -> uncaught.add(throwable));

    try {
      List<ImageState> goodStates = new ArrayList<>();
      ImageRequest bad = cache.request(source, new ImageSize(100, 100), state -> {
        throw new IllegalStateException("bad listener");
      });
      ImageRequest good = cache.request(source, new ImageSize(100, 100), goodStates::add);

      executor.runAll();

      assertThat(goodStates).hasSize(1);
      assertThat(goodStates.get(0)).isInstanceOf(ImageState.Ready.class);
      assertThat(uncaught).hasSize(1);
      assertThat(uncaught).allMatch(throwable -> throwable instanceof IllegalStateException);

      bad.unsubscribe();
      good.unsubscribe();
    }
    finally {
      Thread.currentThread().setUncaughtExceptionHandler(oldHandler);
    }
  }

  @Test
  void usesAvailableImageWithoutCachingOrDecoding() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImmediateImageSource source = ImageTestSupport.immediate("a", image(100, 100));

    List<ImageState> states = new ArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(100, 100), states::add);

    assertThat(request.initialState()).isInstanceOf(ImageState.Ready.class);
    assertThat(states).isEmpty();
    assertThat(executor.size()).isZero();

    List<ImageState> secondStates = new ArrayList<>();
    ImageRequest second = cache.request(source, new ImageSize(100, 100), secondStates::add);

    assertThat(second.initialState()).isInstanceOf(ImageState.Ready.class);
    assertThat(secondStates).isEmpty();
    assertThat(executor.size()).isZero();

    request.unsubscribe();
    second.unsubscribe();
  }

  @Test
  void capsTargetToSourceSize() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    AtomicReference<ImageSize> decodedTarget = new AtomicReference<>();
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> {
      decodedTarget.set(target);

      return image(target.width(), target.height());
    });

    cache.request(source, new ImageSize(200, 200), state -> {});

    executor.runAll();

    assertThat(decodedTarget.get()).isEqualTo(new ImageSize(100, 100));
  }

  @Test
  void reportsPlaceholderSourceWithoutScheduling() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    PlaceholderImageSource source = ImageTestSupport.placeholder(ImageKey.of("test", "a"), "family", 400, 300);

    List<ImageState> states = new ArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(400, 300), states::add);

    assertThat(request.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(states).isEmpty();
    assertThat(executor.size()).isZero();

    request.unsubscribe();
  }

  @Test
  void cancelDoesNotInterruptDecodeAndDiscardsResult() throws Exception {
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    CountDownLatch ready = new CountDownLatch(1);
    AtomicBoolean interrupted = new AtomicBoolean();
    AtomicReference<Thread> decodeThread = new AtomicReference<>();
    Executor executor = task -> decodeThread.set(Thread.ofVirtual().start(task));

    MemoryImageCache cache = new MemoryImageCache(
      executor,
      runnable -> {
        runnable.run();
        ready.countDown();
      },
      1024 * 1024
    );

    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> {
      started.countDown();

      try {
        release.await();
      }
      catch(InterruptedException e) {
        interrupted.set(true);
        Thread.currentThread().interrupt();

        throw new IOException("interrupted", e);
      }

      return image(target.width(), target.height());
    });

    List<ImageState> states = new CopyOnWriteArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(100, 100), states::add);

    assertThat(request.initialState()).isInstanceOf(ImageState.Placeholder.class);

    assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();

    request.unsubscribe();
    release.countDown();

    decodeThread.get().join(5000);

    assertThat(interrupted).isFalse();
    assertThat(states).isEmpty();
    assertThat(source.decodeCount()).isEqualTo(1);

    List<ImageState> retryStates = new CopyOnWriteArrayList<>();
    ImageRequest retry = cache.request(source, new ImageSize(100, 100), retryStates::add);

    assertThat(retry.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
    assertThat(retryStates).hasSize(1);
    assertThat(retryStates.get(0)).isInstanceOf(ImageState.Ready.class);
    assertThat(source.decodeCount()).isEqualTo(2);

    retry.unsubscribe();
  }

  @Test
  void propagatesContractViolationAndCleansUpInFlightRequest() {
    ImageTestSupport.ManualExecutor executor = new ImageTestSupport.ManualExecutor();
    MemoryImageCache cache = new MemoryImageCache(executor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> unfinishedImage(100, 100));

    ImageRequest request = cache.request(source, new ImageSize(100, 100), state -> {});

    assertThat(request.initialState()).isInstanceOf(ImageState.Placeholder.class);

    assertThatThrownBy(executor::runAll)
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("unfinished");

    ImageRequest retry = cache.request(source, new ImageSize(100, 100), state -> {});

    assertThat(retry.initialState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(executor.size()).isEqualTo(1);

    retry.unsubscribe();
  }

  @Test
  void reportsExecutorRejectionAsFailed() {
    Executor rejectingExecutor = command -> {
      throw new RejectedExecutionException("no threads");
    };
    MemoryImageCache cache = new MemoryImageCache(rejectingExecutor, Runnable::run, 1024 * 1024);
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> image(target.width(), target.height()));

    List<ImageState> states = new ArrayList<>();
    ImageRequest request = cache.request(source, new ImageSize(100, 100), states::add);

    assertThat(request.initialState()).isInstanceOf(ImageState.Failed.class);
    assertThat(((ImageState.Failed)request.initialState()).cause()).hasMessageContaining("Unable to schedule");
    assertThat(states).isEmpty();

    request.unsubscribe();
  }
}
