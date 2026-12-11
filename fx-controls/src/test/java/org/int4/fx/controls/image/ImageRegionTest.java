package org.int4.fx.controls.image;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import org.int4.fx.controls.image.testsupport.ImageTestSupport;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.failedImage;
import static org.int4.fx.controls.image.testsupport.ImageTestSupport.image;

class ImageRegionTest {
  @Test
  void preservesRatioByDefault() {
    assertThat(new ImageRegion().isPreserveRatio()).isTrue();
  }

  @Test
  void builderRejectsNullContentBiasImmediately() {
    assertThatThrownBy(() -> ImageRegion.of().contentBias(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  void showsADirectImage() {
    ImageRegion region = new ImageRegion();
    Image image = image(200, 100);

    region.setImage(image);

    assertThat(region.getImage()).isSameAs(image);
    assertThat(region.prefWidth(-1)).isEqualTo(200.0);
    assertThat(region.prefHeight(-1)).isEqualTo(100.0);
    assertThat(region.prefHeight(50)).isEqualTo(25.0);
  }

  @Test
  void clearsTheImageAndPreferredSizeWhenSetToNull() {
    ImageRegion region = new ImageRegion();

    region.setImage(image(200, 100));
    region.setImage(null);

    assertThat(region.getImage()).isNull();
    assertThat(region.prefWidth(-1)).isZero();
    assertThat(region.prefHeight(-1)).isZero();
  }

  @Test
  void computesAspectRatioInsideInsets() {
    ImageRegion region = new ImageRegion();

    region.setPadding(new Insets(2));
    region.setImage(image(800, 450));

    assertThat(region.prefWidth(-1)).isEqualTo(804.0);
    assertThat(region.prefHeight(804)).isEqualTo(454.0);
    assertThat(region.prefWidth(454)).isEqualTo(804.0);
  }

  @Test
  void minimumSizeKeepsInsetsButLetsContentShrinkToZero() {
    ImageRegion region = new ImageRegion();

    region.setPadding(new Insets(2));
    region.setImage(image(800, 450));

    assertThat(region.minWidth(-1)).isEqualTo(4.0);
    assertThat(region.minHeight(-1)).isEqualTo(4.0);
  }

  @Test
  void hasNoPreferredSizeWithoutImage() {
    ImageRegion region = new ImageRegion();

    assertThat(region.prefWidth(-1)).isZero();
    assertThat(region.prefHeight(-1)).isZero();
  }

  @Test
  void fitsLoadedImagePreservingRatio() {
    ImageRegion region = new ImageRegion();

    region.setImage(image(200, 100));
    region.resize(400, 400);
    region.layoutChildren();

    ImageView view = imageViewOf(region);

    assertThat(view.getFitWidth()).isEqualTo(400.0);
    assertThat(view.getFitHeight()).isEqualTo(200.0);
    assertThat(view.getLayoutY()).isEqualTo(100.0);
  }

  @Test
  void clearsImageWithoutDimensions() {
    ImageRegion region = new ImageRegion();

    region.setImage(image(0, 0));
    region.resize(400, 400);
    region.layoutChildren();

    ImageView view = imageViewOf(region);

    assertThat(view.getFitWidth()).isZero();
    assertThat(view.getFitHeight()).isZero();
  }

  @Test
  void clearsFailedImage() {
    ImageRegion region = new ImageRegion();

    region.setImage(failedImage(new IOException("broken")));
    region.resize(400, 400);
    region.layoutChildren();

    ImageView view = imageViewOf(region);

    assertThat(view.getFitWidth()).isZero();
    assertThat(view.getFitHeight()).isZero();
  }

  @Test
  void doesNotShowImageUntilItIsFullyLoaded() {
    ImageRegion region = new ImageRegion();
    ImageTestSupport.LoadingImage loading = new ImageTestSupport.LoadingImage();

    loading.dimensions(200, 100);
    region.setImage(loading.image());

    assertThat(region.getImage()).isNull();
    assertThat(region.prefWidth(-1)).isZero();

    loading.progress(1.0);

    assertThat(region.getImage()).isSameAs(loading.image());
    assertThat(region.prefWidth(-1)).isEqualTo(200.0);
    assertThat(region.prefHeight(-1)).isEqualTo(100.0);
  }

  @Test
  void clearsImageThatFailsWhileLoading() {
    ImageRegion region = new ImageRegion();
    ImageTestSupport.LoadingImage loading = new ImageTestSupport.LoadingImage();

    loading.dimensions(200, 100);
    region.setImage(loading.image());
    loading.fail();

    assertThat(region.getImage()).isNull();
    assertThat(region.prefWidth(-1)).isZero();
  }

  @Test
  void showsImageLoadedFromStream() {
    ImageRegion region = new ImageRegion();
    Image image = new Image(new ByteArrayInputStream(tinyGif()));

    region.setImage(image);

    assertThat(region.getImage()).isSameAs(image);
    assertThat(region.prefWidth(-1)).isEqualTo(1.0);
    assertThat(region.prefHeight(-1)).isEqualTo(1.0);
  }

  private static byte[] tinyGif() {
    return Base64.getDecoder().decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7");
  }

  private static ImageView imageViewOf(ImageRegion region) {
    return (ImageView)region.getChildrenUnmodifiable().get(0);
  }
}
