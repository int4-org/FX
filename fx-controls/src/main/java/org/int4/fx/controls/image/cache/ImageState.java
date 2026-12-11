package org.int4.fx.controls.image.cache;

import java.io.IOException;
import java.util.Objects;

import javafx.scene.image.Image;

import org.int4.fx.controls.image.ImageRegion;

/**
 * The state of an image shown by an {@link ImageRegion}.
 */
public sealed interface ImageState {

  /**
   * No image is set.
   */
  record Empty() implements ImageState {}

  /**
   * An image is expected, but no pixels are available yet.
   */
  record Placeholder() implements ImageState {}

  /**
   * A lower resolution image is available while a better one is being loaded.
   *
   * @param image the temporary image, cannot be {@code null}
   */
  record Temporary(Image image) implements ImageState {

    /**
     * Constructs a new instance.
     */
    public Temporary {
      Objects.requireNonNull(image, "image");
    }
  }

  /**
   * The final image for the requested display size is available.
   *
   * @param image the image, cannot be {@code null}
   */
  record Ready(Image image) implements ImageState {

    /**
     * Constructs a new instance.
     */
    public Ready {
      Objects.requireNonNull(image, "image");
    }
  }

  /**
   * The image could not be loaded.
   *
   * @param cause the cause, cannot be {@code null}
   */
  record Failed(IOException cause) implements ImageState {

    /**
     * Constructs a new instance.
     */
    public Failed {
      Objects.requireNonNull(cause, "cause");
    }
  }

  /**
   * Returns the image available in this state, or {@code null} when there is
   * no image yet.
   *
   * @return an image or {@code null}
   */
  default Image image() {
    return null;
  }
}
