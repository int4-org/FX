package org.int4.fx.controls.image;

import javafx.scene.image.Image;

import org.int4.fx.controls.image.source.DecodingImageSource;
import org.int4.fx.controls.image.source.ImageKey;
import org.int4.fx.controls.image.source.ImageSource;
import org.int4.fx.controls.image.source.ImmediateImageSource;
import org.int4.fx.controls.image.source.PlaceholderImageSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.image;

class ImageSourceTest {
  @Test
  void createsImmediateSourceForImage() {
    Image image = image(100, 50);
    ImmediateImageSource source = ImageSource.of(image);

    assertThat(source.width()).isEqualTo(100);
    assertThat(source.height()).isEqualTo(50);
    assertThat(source.family()).isEqualTo(source.key());
    assertThat(source.image()).isSameAs(image);
  }

  @Test
  void usesProvidedIdentityAndFamily() {
    ImageKey key = ImageKey.of("test", "a");
    Image image = image(100, 50);
    ImmediateImageSource source = ImageSource.of(key, "family", image);

    assertThat(source.key()).isEqualTo(key);
    assertThat(source.family()).isEqualTo("family");
    assertThat(source.image()).isSameAs(image);
  }

  @Test
  void createsPlaceholderSource() {
    PlaceholderImageSource source = ImageSource.placeholder(ImageKey.of("test", "a"), "family", 400, 300);

    assertThat(source.width()).isEqualTo(400);
    assertThat(source.height()).isEqualTo(300);
    assertThat(source.family()).isEqualTo("family");
  }

  @Test
  void createsSourceFromBytes() {
    DecodingImageSource source = ImageSource.fromBytes(ImageKey.of("test", "a"), "family", 4, 2, new byte[] {1, 2, 3});

    assertThat(source.width()).isEqualTo(4);
    assertThat(source.height()).isEqualTo(2);
    assertThat(source.family()).isEqualTo("family");
  }
}
