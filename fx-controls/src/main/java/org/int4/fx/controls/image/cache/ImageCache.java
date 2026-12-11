package org.int4.fx.controls.image.cache;

import java.util.function.Consumer;

import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;

/**
 * Cache for decoded images.
 * <p>
 * Implementations may return a lower resolution image while a better image for
 * the requested target is being loaded.
 */
public interface ImageCache {

  /**
   * Requests the best image for the given target size.
   * <p>
   * Requests must be created on the JavaFX application thread.
   * <p>
   * The returned request carries the state that was available when it was
   * created. The listener is called only for later improvements, on the JavaFX
   * application thread, and never after the request has been unsubscribed.
   * <p>
   * The listener must not throw exceptions. If it does, this is a contract
   * violation: the exception is reported to the current thread's uncaught
   * exception handler so it is clearly visible, and other listeners are still
   * notified.
   * <p>
   * The target size is capped to the source's intrinsic size; larger targets
   * never cause an upscaled decode.
   *
   * @param source the source to load the image from, cannot be {@code null}
   * @param target the target display size, cannot be {@code null}
   * @param listener a listener for later state updates, cannot be {@code null}
   * @return a request carrying the initial state and a subscription, never {@code null}
   * @throws NullPointerException if {@code source}, {@code target}, or {@code listener} is {@code null}
   */
  ImageRequest request(ImageSource source, ImageSize target, Consumer<ImageState> listener);
}
