package org.int4.fx.controls.image.memory;

import javafx.scene.image.Image;

import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;

/**
 * Support methods for working with image sources.
 */
final class ImageSupport {

  /**
   * Verifies that the given image is fully loaded and displayable.
   * <p>
   * This is a postcondition check on an {@link ImageSource} implementation. A
   * violation is a bug in the source, not a recoverable failure.
   *
   * @param source the source that returned the image, cannot be {@code null}
   * @param target the requested target size, cannot be {@code null}
   * @param image the returned image, may be {@code null}
   * @return the image, never {@code null}
   * @throws IllegalStateException when the image is not fully loaded
   */
  static Image requireFinished(ImageSource source, ImageSize target, Image image) {
    Image finished = requireLoaded(source, image);

    if(finished.getWidth() > target.width() || finished.getHeight() > target.height()) {
      throw new IllegalStateException(
        "ImageSource " + describe(source) + " returned an image larger than the target " + target + ": " + finished.getWidth() + "x" + finished.getHeight()
      );
    }

    return finished;
  }

  static Image requireAvailable(ImageSource source, Image image) {
    return requireLoaded(source, image);
  }

  private static Image requireLoaded(ImageSource source, Image image) {
    if(image == null) {
      throw new IllegalStateException("ImageSource " + describe(source) + " returned null");
    }

    if(image.isError()) {
      throw new IllegalStateException("ImageSource " + describe(source) + " returned a failed image", image.getException());
    }

    if(image.getProgress() < 1 || image.getWidth() <= 0 || image.getHeight() <= 0) {
      image.cancel();

      throw new IllegalStateException(
        "ImageSource " + describe(source) + " returned an unfinished image"
          + " (progress=" + image.getProgress() + ", size=" + image.getWidth() + "x" + image.getHeight() + ")"
      );
    }

    return image;
  }

  private static String describe(ImageSource source) {
    return source.getClass().getName() + "[" + source.key() + "]";
  }

  private ImageSupport() {}
}
