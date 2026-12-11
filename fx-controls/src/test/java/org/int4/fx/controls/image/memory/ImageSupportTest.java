package org.int4.fx.controls.image.memory;

import java.io.IOException;

import javafx.scene.image.Image;

import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.testsupport.ImageTestSupport;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.failedImage;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.image;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.unfinishedImage;

class ImageSupportTest {
  @Test
  void acceptsFullyLoadedImage() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);
    Image image = image(100, 100);

    assertThat(ImageSupport.requireFinished(source, new ImageSize(100, 100), image)).isSameAs(image);
  }

  @Test
  void acceptsAvailableImage() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);
    Image image = image(100, 100);

    assertThat(ImageSupport.requireAvailable(source, image)).isSameAs(image);
  }

  @Test
  void acceptsAvailableImageOfAnySize() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);
    Image smaller = image(50, 50);
    Image larger = image(200, 200);

    assertThat(ImageSupport.requireAvailable(source, smaller)).isSameAs(smaller);
    assertThat(ImageSupport.requireAvailable(source, larger)).isSameAs(larger);
  }

  @Test
  void acceptsImageSmallerThanTarget() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);
    Image image = image(50, 50);

    assertThat(ImageSupport.requireFinished(source, new ImageSize(100, 100), image)).isSameAs(image);
  }

  @Test
  void rejectsImageLargerThanTarget() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);

    assertThatThrownBy(() -> ImageSupport.requireFinished(source, new ImageSize(50, 50), image(100, 100)))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("larger than the target");
  }

  @Test
  void rejectsNullImage() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);

    assertThatThrownBy(() -> ImageSupport.requireFinished(source, new ImageSize(100, 100), null))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("returned null");
  }

  @Test
  void rejectsFailedImage() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);
    IOException cause = new IOException("broken");

    assertThatThrownBy(() -> ImageSupport.requireFinished(source, new ImageSize(100, 100), failedImage(cause)))
      .isInstanceOf(IllegalStateException.class)
      .hasCause(cause);
  }

  @Test
  void rejectsUnfinishedImage() {
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 100, 100, target -> null);

    assertThatThrownBy(() -> ImageSupport.requireFinished(source, new ImageSize(100, 100), unfinishedImage(100, 100)))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("unfinished");
  }
}
