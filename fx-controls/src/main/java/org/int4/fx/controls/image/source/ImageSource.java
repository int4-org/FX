package org.int4.fx.controls.image.source;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

import javafx.scene.image.Image;

/**
 * A source of images with an intrinsic size that is known before any pixels are
 * loaded.
 * <p>
 * A source is either {@link ImmediateImageSource immediately available},
 * {@link DecodingImageSource decodable on demand}, or a
 * {@link PlaceholderImageSource placeholder} that only reserves layout space.
 * <p>
 * Instances are created with the static factory methods on this interface.
 */
public sealed interface ImageSource permits ImmediateImageSource, DecodingImageSource, PlaceholderImageSource {

  /**
   * A function that decodes an image at a given target size.
   */
  @FunctionalInterface
  interface Decoder {

    /**
     * Decodes the image at the given target size.
     *
     * @param targetWidth the target width, must be positive
     * @param targetHeight the target height, must be positive
     * @return the decoded image, never {@code null}
     * @throws IOException when the image could not be decoded
     */
    Image decode(int targetWidth, int targetHeight) throws IOException;
  }

  /**
   * Creates a source for an already loaded image.
   * <p>
   * A new key is generated for each call. Use
   * {@link #of(ImageKey, Object, Image)} when the image needs a stable identity,
   * for example when it is an update of an existing image.
   *
   * @param image the image, cannot be {@code null}
   * @return an image source, never {@code null}
   * @throws NullPointerException if {@code image} is {@code null}
   * @throws IllegalArgumentException if the image is not fully loaded
   */
  static ImmediateImageSource of(Image image) {
    Objects.requireNonNull(image, "image");

    return of(new ImageKey("image", UUID.randomUUID().toString(), 0), null, image);
  }

  /**
   * Creates a source for an already loaded image with a stable identity.
   *
   * @param key the image key, cannot be {@code null}
   * @param family the logical family, may be {@code null} to use the key
   * @param image the image, cannot be {@code null}
   * @return an image source, never {@code null}
   * @throws NullPointerException if {@code key} or {@code image} is {@code null}
   * @throws IllegalArgumentException if the image is not fully loaded
   */
  static ImmediateImageSource of(ImageKey key, Object family, Image image) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(image, "image");

    ImageSize size = finishedSize(image);

    return new ImmediateImageSourceImpl(key, effectiveFamily(key, family), size.width(), size.height(), image);
  }

  /**
   * Creates a source that only reserves layout space for an image of the given
   * size.
   *
   * @param key the image key, cannot be {@code null}
   * @param family the logical family, may be {@code null} to use the key
   * @param width the intrinsic width, must be positive
   * @param height the intrinsic height, must be positive
   * @return a placeholder source, never {@code null}
   * @throws NullPointerException if {@code key} is {@code null}
   * @throws IllegalArgumentException if {@code width} or {@code height} is not positive
   */
  static PlaceholderImageSource placeholder(ImageKey key, Object family, int width, int height) {
    Objects.requireNonNull(key, "key");

    ImageSize size = new ImageSize(width, height);

    return new PlaceholderImageSourceImpl(key, effectiveFamily(key, family), size.width(), size.height());
  }

  /**
   * Creates a source that decodes an image from bytes.
   * <p>
   * The supplied size is the advertised intrinsic size; the bytes are decoded
   * at the requested target size.
   *
   * @param key the image key, cannot be {@code null}
   * @param family the logical family, may be {@code null} to use the key
   * @param width the intrinsic width, must be positive
   * @param height the intrinsic height, must be positive
   * @param data the encoded image data, cannot be {@code null}
   * @return an image source, never {@code null}
   * @throws NullPointerException if {@code key} or {@code data} is {@code null}
   * @throws IllegalArgumentException if {@code width} or {@code height} is not positive
   */
  static DecodingImageSource fromBytes(ImageKey key, Object family, int width, int height, byte[] data) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(data, "data");

    ImageSize size = new ImageSize(width, height);

    return of(key, family, size.width(), size.height(), (targetWidth, targetHeight) ->
      new Image(new ByteArrayInputStream(data), targetWidth, targetHeight, false, true)
    );
  }

  /**
   * Creates a source with a custom decoder and a known intrinsic size.
   *
   * @param key the image key, cannot be {@code null}
   * @param family the logical family, may be {@code null} to use the key
   * @param width the intrinsic width, must be positive
   * @param height the intrinsic height, must be positive
   * @param decoder the decoder, cannot be {@code null}
   * @return an image source, never {@code null}
   * @throws NullPointerException if {@code key} or {@code decoder} is {@code null}
   * @throws IllegalArgumentException if {@code width} or {@code height} is not positive
   */
  static DecodingImageSource of(ImageKey key, Object family, int width, int height, Decoder decoder) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(decoder, "decoder");

    ImageSize size = new ImageSize(width, height);

    return new DecodingImageSourceImpl(key, effectiveFamily(key, family), size.width(), size.height(), decoder);
  }

  /**
   * Returns the logical identity of this image.
   * <p>
   * Sources that represent different versions of the same logical image (for
   * example progress frames, the final image, and an upscaled version) should
   * return the same family. Unrelated images should return different families.
   * A UI can use this to decide whether a source change is an update or a
   * replacement.
   * <p>
   * The returned object must have stable {@code equals}/{@code hashCode}
   * semantics. The default returns {@link #key() key}, treating every distinct
   * image version as unrelated.
   *
   * @return the logical identity, never {@code null}
   */
  default Object family() {
    return key();
  }

  /**
   * Returns the stable identity of this image.
   *
   * @return the identity, never {@code null}
   */
  ImageKey key();

  /**
   * Returns the intrinsic size of this image.
   *
   * @return the intrinsic size, never {@code null}
   */
  default ImageSize size() {
    return new ImageSize(width(), height());
  }

  /**
   * Returns the intrinsic width of this image in pixels.
   *
   * @return the intrinsic width, must be positive
   */
  int width();

  /**
   * Returns the intrinsic height of this image in pixels.
   *
   * @return the intrinsic height, must be positive
   */
  int height();

  private static Object effectiveFamily(ImageKey key, Object family) {
    return family == null ? key : family;
  }

  private static ImageSize finishedSize(Image image) {
    if(image.isError() || image.getProgress() < 1 || image.getWidth() <= 0 || image.getHeight() <= 0) {
      throw new IllegalArgumentException("image must be fully loaded");
    }

    return new ImageSize((int)Math.round(image.getWidth()), (int)Math.round(image.getHeight()));
  }
}
