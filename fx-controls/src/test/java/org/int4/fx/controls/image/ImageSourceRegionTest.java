package org.int4.fx.controls.image;

import org.int4.fx.controls.image.cache.ImageState;
import org.int4.fx.controls.image.source.ImageKey;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;
import org.int4.fx.controls.image.testsupport.ImageTestSupport;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.image;

class ImageSourceRegionTest {
  @Test
  void doesNotRequestLayoutWhenPreferredSizeIsUnchanged() {
    ImageSourceRegion region = new ImageSourceRegion();

    region.setPreferredSize(new ImageSize(200, 100));
    region.layout();

    region.setPreferredSize(new ImageSize(200, 100));

    assertThat(region.isNeedsLayout()).isFalse();
  }

  @Test
  void reportsIntrinsicSizeBeforeAnyPixelsAreLoaded() {
    ImageSourceRegion region = new ImageSourceRegion();
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 200, 100, target -> image(target.width(), target.height()));

    region.setSource(source);

    assertThat(region.prefWidth(-1)).isEqualTo(200.0);
    assertThat(region.prefHeight(-1)).isEqualTo(100.0);
    assertThat(region.prefHeight(50)).isEqualTo(25.0);
    assertThat(region.getState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(region.getImage()).isNull();
    assertThat(source.decodeCount()).isZero();
  }

  @Test
  void usesAdvertisedSizeWhenNotLimited() {
    ImageSourceRegion region = new ImageSourceRegion();
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    assertThat(region.targetSize(source)).isEqualTo(new ImageSize(400, 300));
  }

  @Test
  void capsDecodeSizeToConfiguredMaximum() {
    ImageSourceRegion region = new ImageSourceRegion();
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    region.setMaxDecodeSize(new ImageSize(200, 200));

    assertThat(region.targetSize(source)).isEqualTo(new ImageSize(200, 150));

    region.setMaxDecodeSize(new ImageSize(100, 100));

    assertThat(region.targetSize(source)).isEqualTo(new ImageSize(100, 75));
  }

  @Test
  void ignoresMaximumLargerThanSource() {
    ImageSourceRegion region = new ImageSourceRegion();
    ImageTestSupport.Source source = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height()));

    region.setMaxDecodeSize(new ImageSize(1000, 1000));

    assertThat(region.targetSize(source)).isEqualTo(new ImageSize(400, 300));
  }

  @Test
  void treatsSourcesWithSameFamilyAndSizeAsUpdates() {
    ImageTestSupport.Source oldSource = new ImageTestSupport.Source("a", 400, 300, target -> image(target.width(), target.height())).withFamily("family");
    ImageTestSupport.Source updatedSource = new ImageTestSupport.Source("b", 400, 300, target -> image(target.width(), target.height())).withFamily("family");
    ImageTestSupport.Source resizedSource = new ImageTestSupport.Source("c", 800, 600, target -> image(target.width(), target.height())).withFamily("family");
    ImageTestSupport.Source unrelatedSource = new ImageTestSupport.Source("d", 400, 300, target -> image(target.width(), target.height())).withFamily("other");

    assertThat(ImageSourceRegion.isUpdate(oldSource, updatedSource)).isTrue();
    assertThat(ImageSourceRegion.isUpdate(oldSource, resizedSource)).isFalse();
    assertThat(ImageSourceRegion.isUpdate(oldSource, unrelatedSource)).isFalse();
    assertThat(ImageSourceRegion.isUpdate(null, updatedSource)).isFalse();
    assertThat(ImageSourceRegion.isUpdate(oldSource, null)).isFalse();
  }

  @Test
  void usesPlaceholderSourceForLayoutWithoutImage() {
    ImageSourceRegion region = new ImageSourceRegion();

    region.setSource(ImageSource.placeholder(ImageKey.of("test", "a"), "family", 400, 300));

    assertThat(region.prefWidth(-1)).isEqualTo(400.0);
    assertThat(region.prefHeight(-1)).isEqualTo(300.0);
    assertThat(region.getState()).isInstanceOf(ImageState.Placeholder.class);
    assertThat(region.getImage()).isNull();
  }

  @Test
  void hasNoPreferredSizeWithoutSource() {
    ImageSourceRegion region = new ImageSourceRegion();

    assertThat(region.prefWidth(-1)).isZero();
    assertThat(region.prefHeight(-1)).isZero();
    assertThat(region.getState()).isInstanceOf(ImageState.Empty.class);
  }
}
