package org.int4.fx.controls;

import java.util.List;

import javafx.css.CssMetaData;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import org.int4.fx.controls.image.AbstractImageRegion;
import org.int4.fx.controls.image.ImageRegion;
import org.int4.fx.core.util.StyleSheets;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ImageRegionCssTest extends FXTest {
  @Test
  void exposesCssProperties() {
    List<String> properties = AbstractImageRegion.getClassCssMetaData().stream()
      .map(CssMetaData::getProperty)
      .toList();

    assertThat(properties).contains(
      "-fx-preserve-ratio",
      "-fx-fade-in-duration",
      "-fx-cross-fade-duration"
    );
  }

  @Test
  void durationsDefaultToTwoHundredMilliseconds() {
    ImageRegion region = new ImageRegion();

    assertThat(region.getFadeInDuration()).isEqualTo(Duration.millis(200));
    assertThat(region.getCrossFadeDuration()).isEqualTo(Duration.millis(200));
  }

  @Test
  void appliesCssProperties() {
    ImageRegion region = new ImageRegion();
    Scene scene = new Scene(new StackPane(region), 100, 100);

    scene.getStylesheets().add(StyleSheets.inline(
      """
      .image-region {
        -fx-preserve-ratio: false;
        -fx-fade-in-duration: 150ms;
        -fx-cross-fade-duration: 0.25s;
      }
      """
    ));

    region.applyCss();

    assertThat(region.isPreserveRatio()).isFalse();
    assertThat(region.getFadeInDuration()).isEqualTo(Duration.millis(150));
    assertThat(region.getCrossFadeDuration()).isEqualTo(Duration.millis(250));
  }
}
