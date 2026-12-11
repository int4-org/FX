package org.int4.fx.controls.image.cache;

import javafx.util.Subscription;

/**
 * A request for the best image available for a target size.
 * <p>
 * The state that was available when the request was created is returned by
 * {@link #initialState()}. The listener passed when creating the request is
 * notified only of later improvements.
 * <p>
 * Requests must be created on the JavaFX application thread. Listeners are also
 * notified on the JavaFX application thread.
 */
public interface ImageRequest extends Subscription {

  /**
   * Returns the best state available when the request was created.
   *
   * @return the initial state, never {@code null}
   */
  ImageState initialState();
}
