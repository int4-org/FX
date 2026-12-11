package org.int4.fx.controls.image.source;

import javafx.scene.image.Image;

/**
 * An {@link ImageSource} whose image is fully loaded and available
 * immediately.
 * <p>
 * Implementations must provide an image that is ready to display: it must not
 * be in an error state, loading must be complete, and it must have positive
 * dimensions.
 */
public sealed interface ImmediateImageSource extends ImageSource permits ImmediateImageSourceImpl {

  /**
   * Returns a fully loaded image.
   * <p>
   * This method must return instantly and must not perform I/O or decoding.
   * The returned image must be ready to display: it must not be in an error
   * state, its {@link Image#getProgress() progress} must be {@code 1}, and it
   * must have positive dimensions. The image is not required to match
   * {@link #size()}.
   *
   * @return a fully loaded image, never {@code null}
   */
  Image image();
}
