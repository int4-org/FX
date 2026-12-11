package org.int4.fx.controls.image.source;

import java.io.IOException;

import javafx.scene.image.Image;

/**
 * An {@link ImageSource} whose image must be decoded on demand.
 */
public non-sealed interface DecodingImageSource extends ImageSource {

  /**
   * Decodes an image suitable for the given display target.
   * <p>
   * Implementations must return a fully loaded image. They may use a stored
   * thumbnail, decode at a reduced size, or decode at full size as appropriate
   * for the target. The returned image must not exceed the target in either
   * dimension; it may be smaller.
   * <p>
   * The target is always within this source's advertised size:
   * {@code targetWidth <= width()} and {@code targetHeight <= height()}.
   *
   * @param targetWidth the target display width in pixels, in the range {@code 1..width()}
   * @param targetHeight the target display height in pixels, in the range {@code 1..height()}
   * @return a fully loaded image, never {@code null}
   * @throws IllegalArgumentException if {@code targetWidth} is less than 1 or greater than
   *   {@link #width()}, or {@code targetHeight} is less than 1 or greater than {@link #height()}
   * @throws IOException when the image could not be loaded or decoded
   */
  Image decode(int targetWidth, int targetHeight) throws IOException;
}
