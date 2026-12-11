package org.int4.fx.controls.image.source;

import java.util.Objects;

import javafx.scene.image.Image;

record ImmediateImageSourceImpl(ImageKey key, Object family, int width, int height, Image image) implements ImmediateImageSource {
  ImmediateImageSourceImpl {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(family, "family");
    Objects.requireNonNull(image, "image");

    if(image.isError() || image.getProgress() < 1 || image.getWidth() <= 0 || image.getHeight() <= 0) {
      throw new IllegalArgumentException("image must be fully loaded");
    }
  }
}
