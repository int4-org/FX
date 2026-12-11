package org.int4.fx.controls.image.source;

/**
 * The size of an image in pixels.
 *
 * @param width the width, must be positive
 * @param height the height, must be positive
 */
public record ImageSize(int width, int height) implements Comparable<ImageSize> {

  /**
   * Constructs a new instance.
   */
  public ImageSize {
    if(width <= 0) {
      throw new IllegalArgumentException("width must be positive: " + width);
    }
    if(height <= 0) {
      throw new IllegalArgumentException("height must be positive: " + height);
    }
  }

  /**
   * Returns the area of this size in pixels.
   *
   * @return the area in pixels
   */
  public long area() {
    return (long)width * height;
  }

  /**
   * Returns whether this size covers the given size in both dimensions.
   *
   * @param other the size to check, cannot be {@code null}
   * @return {@code true} when this size is at least as large in both dimensions
   * @throws NullPointerException when {@code other} is {@code null}
   */
  public boolean covers(ImageSize other) {
    return width >= other.width && height >= other.height;
  }

  /**
   * Returns the aspect ratio of this size, defined as width divided by height.
   *
   * @return the aspect ratio
   */
  public double aspectRatio() {
    return (double)width / height;
  }

  /**
   * Returns a size that fits within the given maximum, preserving this size's
   * aspect ratio. If this size already fits, it is returned unchanged. The
   * result never exceeds the maximum in either dimension.
   *
   * @param max the maximum size, cannot be {@code null}
   * @return a size that fits within {@code max}, never {@code null}
   * @throws NullPointerException when {@code max} is {@code null}
   */
  public ImageSize fitWithin(ImageSize max) {
    double scale = Math.min(1.0, Math.min(max.width / (double)width, max.height / (double)height));

    if(scale >= 1.0) {
      return this;
    }

    return new ImageSize(
      Math.min(max.width, Math.max(1, (int)Math.round(width * scale))),
      Math.min(max.height, Math.max(1, (int)Math.round(height * scale)))
    );
  }

  @Override
  public int compareTo(ImageSize other) {
    int result = Integer.compare(width, other.width);

    return result != 0 ? result : Integer.compare(height, other.height);
  }
}
