package org.int4.fx.controls.image.source;

import java.util.Objects;

record PlaceholderImageSourceImpl(ImageKey key, Object family, int width, int height) implements PlaceholderImageSource {
  PlaceholderImageSourceImpl {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(family, "family");

    if(width < 1 || height < 1) {
      throw new IllegalArgumentException("width and height must be positive");
    }
  }
}
