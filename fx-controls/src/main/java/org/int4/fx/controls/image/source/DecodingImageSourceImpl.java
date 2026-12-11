package org.int4.fx.controls.image.source;

import java.io.IOException;
import java.util.Objects;

import javafx.scene.image.Image;

record DecodingImageSourceImpl(ImageKey key, Object family, int width, int height, ImageSource.Decoder decoder) implements DecodingImageSource {
  DecodingImageSourceImpl {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(family, "family");
    Objects.requireNonNull(decoder, "decoder");

    if(width < 1 || height < 1) {
      throw new IllegalArgumentException("width and height must be positive");
    }
  }

  @Override
  public Image decode(int targetWidth, int targetHeight) throws IOException {
    if(targetWidth < 1 || targetWidth > width || targetHeight < 1 || targetHeight > height) {
      throw new IllegalArgumentException(
        "Invalid target size: " + targetWidth + "x" + targetHeight + " for " + width + "x" + height
      );
    }

    return decoder.decode(targetWidth, targetHeight);
  }
}
