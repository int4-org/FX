package org.int4.fx.controls.image.source;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ImageSizeTest {
  @Test
  void returnsSameSizeWhenItFits() {
    ImageSize size = new ImageSize(100, 50);

    assertThat(size.fitWithin(new ImageSize(200, 200))).isSameAs(size);
    assertThat(size.fitWithin(new ImageSize(100, 50))).isSameAs(size);
  }

  @Test
  void scalesDownPreservingAspectRatio() {
    assertThat(new ImageSize(400, 300).fitWithin(new ImageSize(256, 256))).isEqualTo(new ImageSize(256, 192));
  }

  @Test
  void scalesDownTargetAspectToFitMaximum() {
    assertThat(new ImageSize(1000, 100).fitWithin(new ImageSize(400, 300))).isEqualTo(new ImageSize(400, 40));
  }
}
