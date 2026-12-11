package org.int4.fx.controls.image;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.CssMetaData;
import javafx.css.SimpleStyleableBooleanProperty;
import javafx.css.SimpleStyleableObjectProperty;
import javafx.css.Styleable;
import javafx.css.StyleableBooleanProperty;
import javafx.css.StyleableObjectProperty;
import javafx.css.StyleableProperty;
import javafx.css.converter.BooleanConverter;
import javafx.css.converter.DurationConverter;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.util.Duration;

import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;

/**
 * Base class for layout friendly image display regions.
 * <p>
 * This class owns the image layers and their layout. It does not know where the
 * image comes from; concrete subclasses provide either a direct {@link Image} or
 * an {@link ImageSource}.
 * <h2>CSS</h2>
 * The following CSS properties are supported:
 * <ul>
 *   <li>{@code -fx-preserve-ratio} (boolean, default {@code true})</li>
 *   <li>{@code -fx-fade-in-duration} (duration, default {@code 200ms}; use {@code 0ms} to disable)</li>
 *   <li>{@code -fx-cross-fade-duration} (duration, default {@code 200ms}; use {@code 0ms} to disable)</li>
 * </ul>
 */
public abstract class AbstractImageRegion extends Region {
  private static final Duration DEFAULT_TRANSITION_DURATION = Duration.millis(200);

  private static final CssMetaData<AbstractImageRegion, Boolean> PRESERVE_RATIO =
    new CssMetaData<>("-fx-preserve-ratio", BooleanConverter.getInstance(), true) {
      @Override
      public boolean isSettable(AbstractImageRegion node) {
        return !node.preserveRatio.isBound();
      }

      @Override
      public StyleableProperty<Boolean> getStyleableProperty(AbstractImageRegion node) {
        return node.preserveRatio;
      }
    };

  private static final CssMetaData<AbstractImageRegion, Duration> FADE_IN_DURATION =
    new CssMetaData<>("-fx-fade-in-duration", DurationConverter.getInstance(), DEFAULT_TRANSITION_DURATION) {
      @Override
      public boolean isSettable(AbstractImageRegion node) {
        return !node.fadeInDuration.isBound();
      }

      @Override
      public StyleableProperty<Duration> getStyleableProperty(AbstractImageRegion node) {
        return node.fadeInDuration;
      }
    };

  private static final CssMetaData<AbstractImageRegion, Duration> CROSS_FADE_DURATION =
    new CssMetaData<>("-fx-cross-fade-duration", DurationConverter.getInstance(), DEFAULT_TRANSITION_DURATION) {
      @Override
      public boolean isSettable(AbstractImageRegion node) {
        return !node.crossFadeDuration.isBound();
      }

      @Override
      public StyleableProperty<Duration> getStyleableProperty(AbstractImageRegion node) {
        return node.crossFadeDuration;
      }
    };

  private static final List<CssMetaData<? extends Styleable, ?>> STYLEABLES;

  static {
    List<CssMetaData<? extends Styleable, ?>> styleables = new ArrayList<>(Region.getClassCssMetaData());

    styleables.add(PRESERVE_RATIO);
    styleables.add(FADE_IN_DURATION);
    styleables.add(CROSS_FADE_DURATION);

    STYLEABLES = List.copyOf(styleables);
  }

  private final ReadOnlyObjectWrapper<Image> image = new ReadOnlyObjectWrapper<>(this, "image");
  private final ReadOnlyObjectWrapper<ImageSize> preferredSize = new ReadOnlyObjectWrapper<>(this, "preferredSize");
  private final StyleableBooleanProperty preserveRatio = new SimpleStyleableBooleanProperty(PRESERVE_RATIO, this, "preserveRatio", true);
  private final ObjectProperty<Orientation> contentBias = new SimpleObjectProperty<>(this, "contentBias", Orientation.HORIZONTAL);
  private final StyleableObjectProperty<Duration> fadeInDuration = new SimpleStyleableObjectProperty<>(FADE_IN_DURATION, this, "fadeInDuration", DEFAULT_TRANSITION_DURATION);
  private final StyleableObjectProperty<Duration> crossFadeDuration = new SimpleStyleableObjectProperty<>(CROSS_FADE_DURATION, this, "crossFadeDuration", DEFAULT_TRANSITION_DURATION);

  private final ImageView imageView = new ImageView();
  private final ImageView transitionImageView = new ImageView();

  private Timeline transition;

  /**
   * Creates an image region.
   */
  protected AbstractImageRegion() {
    getStyleClass().add("image-region");

    for(ImageView view : new ImageView[] {imageView, transitionImageView}) {
      view.getStyleClass().add("image-region-image");
      view.setManaged(false);
      view.setPreserveRatio(false);
      view.setSmooth(true);
    }

    getChildren().addAll(imageView, transitionImageView);

    preserveRatio.addListener(_ -> setNeedsLayout(true));  // doesn't change size, so no need for a full layout
    preferredSize.addListener(_ -> requestLayout());
    contentBias.addListener(_ -> requestLayout());
  }

  /**
   * Returns the property containing the image currently shown, or
   * {@code null} when no image is available.
   *
   * @return the image property, never {@code null}
   */
  public final ReadOnlyObjectProperty<Image> imageProperty() {
    return image.getReadOnlyProperty();
  }

  /**
   * Returns the image currently shown, or {@code null}.
   *
   * @return the image or {@code null}
   */
  public final Image getImage() {
    return image.get();
  }

  /**
   * Returns the preferred size property.
   * <p>
   * This is the size the region uses for layout, independent of the actual
   * dimensions of the displayed image.
   *
   * @return the preferred size property, never {@code null}
   */
  public final ReadOnlyObjectProperty<ImageSize> preferredSizeProperty() {
    return preferredSize.getReadOnlyProperty();
  }

  /**
   * Returns the preferred size used for layout.
   *
   * @return the preferred size or {@code null}
   */
  public final ImageSize getPreferredSize() {
    return preferredSize.get();
  }

  /**
   * Sets the preferred size used for layout.
   *
   * @param preferredSize the preferred size, may be {@code null}
   */
  protected final void setPreferredSize(ImageSize preferredSize) {
    if(!Objects.equals(this.preferredSize.get(), preferredSize)) {
      this.preferredSize.set(preferredSize);
    }
  }

  /**
   * Returns the preserve ratio property.
   * <p>
   * When {@code true} (the default), the image is scaled to fit while
   * preserving its aspect ratio, and centered. When {@code false}, the image
   * is stretched to fill the content area.
   *
   * @return the preserve ratio property, never {@code null}
   */
  public final BooleanProperty preserveRatioProperty() {
    return preserveRatio;
  }

  /**
   * Returns whether the aspect ratio is preserved.
   *
   * @return {@code true} when the aspect ratio is preserved
   */
  public final boolean isPreserveRatio() {
    return preserveRatio.get();
  }

  /**
   * Sets whether the aspect ratio should be preserved.
   *
   * @param preserveRatio {@code true} to preserve the aspect ratio
   */
  public final void setPreserveRatio(boolean preserveRatio) {
    this.preserveRatio.set(preserveRatio);
  }

  /**
   * Returns the content bias property.
   * <p>
   * This controls which dimension depends on the other. The default is
   * {@link Orientation#HORIZONTAL}: the height is derived from the width.
   *
   * @return the content bias property, never {@code null}
   */
  public final ObjectProperty<Orientation> contentBiasProperty() {
    return contentBias;
  }

  /**
   * Sets the content bias.
   *
   * @param contentBias the content bias, cannot be {@code null}
   * @throws NullPointerException if {@code contentBias} is {@code null}
   */
  public final void setContentBias(Orientation contentBias) {
    this.contentBias.set(Objects.requireNonNull(contentBias, "contentBias"));
  }

  /**
   * Returns the fade-in duration property.
   * <p>
   * This duration is used when an image is shown while no image is currently
   * displayed. A {@code null} or zero duration disables the fade-in.
   *
   * @return the fade-in duration property, never {@code null}
   */
  public final ObjectProperty<Duration> fadeInDurationProperty() {
    return fadeInDuration;
  }

  /**
   * Returns the fade-in duration.
   *
   * @return the fade-in duration, may be {@code null}
   */
  public final Duration getFadeInDuration() {
    return fadeInDuration.get();
  }

  /**
   * Sets the fade-in duration.
   *
   * @param fadeInDuration the duration, may be {@code null} to disable fade-in
   */
  public final void setFadeInDuration(Duration fadeInDuration) {
    this.fadeInDuration.set(fadeInDuration);
  }

  /**
   * Returns the cross-fade duration property.
   * <p>
   * This duration is used when one image is replaced by another while an image
   * is currently displayed. A {@code null} or zero duration disables the
   * cross-fade.
   *
   * @return the cross-fade duration property, never {@code null}
   */
  public final ObjectProperty<Duration> crossFadeDurationProperty() {
    return crossFadeDuration;
  }

  /**
   * Returns the cross-fade duration.
   *
   * @return the cross-fade duration, may be {@code null}
   */
  public final Duration getCrossFadeDuration() {
    return crossFadeDuration.get();
  }

  /**
   * Sets the cross-fade duration.
   *
   * @param crossFadeDuration the duration, may be {@code null} to disable cross-fade
   */
  public final void setCrossFadeDuration(Duration crossFadeDuration) {
    this.crossFadeDuration.set(crossFadeDuration);
  }

  @Override
  public List<CssMetaData<? extends Styleable, ?>> getCssMetaData() {
    return getClassCssMetaData();
  }

  /**
   * Returns the CSS metadata associated with this class.
   *
   * @return the CSS metadata, never {@code null}
   */
  public static List<CssMetaData<? extends Styleable, ?>> getClassCssMetaData() {
    return STYLEABLES;
  }

  /**
   * Shows the given image.
   *
   * @param image the image, may be {@code null} to clear the image
   * @throws IllegalArgumentException if the image is not fully loaded
   */
  protected final void showImage(Image image) {
    showImage(image, true);
  }

  /**
   * Shows the given image, optionally fading it in when no image was shown
   * before.
   *
   * @param image the image, may be {@code null} to clear the image
   * @param fadeIn whether to fade in when no image was shown before
   * @throws IllegalArgumentException if the image is not fully loaded
   */
  protected final void showImage(Image image, boolean fadeIn) {
    if(image == null) {
      clearImage();

      return;
    }

    if(image.isError() || image.getProgress() < 1 || image.getWidth() <= 0 || image.getHeight() <= 0) {
      throw new IllegalArgumentException("image must be fully loaded");
    }

    this.image.set(image);

    if(imageView.getImage() == null) {
      if(transition != null) {
        transition.stop();
        transition = null;
      }

      transitionImageView.setImage(null);
      transitionImageView.setOpacity(0);
      imageView.setImage(image);

      if(fadeIn) {
        startFadeIn();
      }
      else {
        imageView.setOpacity(1);
      }
    }
    else if(image == imageView.getImage()) {
      if(transition == null) {
        imageView.setOpacity(1);
      }
    }
    else if(image == transitionImageView.getImage()) {
      // already transitioning to this image
    }
    else {
      if(transition != null) {
        promoteTransition();
      }

      if(image == imageView.getImage()) {
        imageView.setOpacity(1);
      }
      else {
        startCrossFade(image);
      }
    }

    setNeedsLayout(true);  // triggers layoutChildren(), which will update fitWidth/Height on the ImageViews
  }

  /**
   * Clears the currently shown image.
   */
  protected final void clearImage() {
    image.set(null);

    if(transition != null) {
      transition.stop();
      transition = null;
    }

    imageView.setImage(null);
    imageView.setOpacity(1);
    transitionImageView.setImage(null);
    transitionImageView.setOpacity(0);
  }

  private void startFadeIn() {
    Duration duration = fadeInDuration.get();

    if(isAnimated(duration) && isShowing()) {
      imageView.setOpacity(0);

      Timeline timeline = new Timeline(
        new KeyFrame(Duration.ZERO, new KeyValue(imageView.opacityProperty(), 0.0)),
        new KeyFrame(duration, new KeyValue(imageView.opacityProperty(), 1.0, Interpolator.EASE_BOTH))
      );

      timeline.setOnFinished(event -> {
        imageView.setOpacity(1);
        transition = null;
      });

      transition = timeline;
      timeline.playFromStart();
    }
    else {
      imageView.setOpacity(1);
      transition = null;
    }
  }

  private void startCrossFade(Image image) {
    transitionImageView.setImage(image);
    transitionImageView.setOpacity(0);
    imageView.setOpacity(1);

    Duration duration = crossFadeDuration.get();

    if(isAnimated(duration) && isShowing()) {
      Timeline timeline = new Timeline(
        new KeyFrame(Duration.ZERO, new KeyValue(transitionImageView.opacityProperty(), 0.0)),
        new KeyFrame(duration, new KeyValue(transitionImageView.opacityProperty(), 1.0, Interpolator.EASE_BOTH))
      );

      timeline.setOnFinished(event -> promoteTransition());

      transition = timeline;

      timeline.playFromStart();
    }
    else {
      promoteTransition();
    }
  }

  private void promoteTransition() {
    if(transition != null) {
      transition.stop();
      transition = null;
    }

    Image incoming = transitionImageView.getImage();

    if(incoming != null) {
      imageView.setImage(incoming);
      transitionImageView.setImage(null);
      transitionImageView.setOpacity(0);
    }

    imageView.setOpacity(1);
  }

  private boolean isShowing() {
    Scene scene = getScene();

    if(scene == null || scene.getWindow() == null || !scene.getWindow().isShowing()) {
      return false;
    }

    for(Node node = this; node != null; node = node.getParent()) {
      if(!node.isVisible()) {
        return false;
      }
    }

    return true;
  }

  private static boolean isAnimated(Duration duration) {
    return duration != null && !duration.isUnknown() && !duration.isIndefinite() && duration.greaterThan(Duration.ZERO);
  }

  @Override
  public Orientation getContentBias() {
    return contentBias.get();
  }

  @Override
  protected double computePrefWidth(double height) {
    ImageSize size = preferredSize.get();

    if(size == null) {
      return 0;
    }

    Insets insets = getInsets();
    double insetsWidth = snapSpaceX(insets.getLeft()) + snapSpaceX(insets.getRight());
    double insetsHeight = snapSpaceY(insets.getTop()) + snapSpaceY(insets.getBottom());
    double contentWidth = size.width();

    if(height >= 0) {
      double contentHeight = Math.max(0, height - insetsHeight);

      contentWidth = contentHeight * size.aspectRatio();
    }

    return insetsWidth + snapSizeX(contentWidth);
  }

  @Override
  protected double computePrefHeight(double width) {
    ImageSize size = preferredSize.get();

    if(size == null) {
      return 0;
    }

    Insets insets = getInsets();
    double insetsWidth = snapSpaceX(insets.getLeft()) + snapSpaceX(insets.getRight());
    double insetsHeight = snapSpaceY(insets.getTop()) + snapSpaceY(insets.getBottom());
    double contentHeight = size.height();

    if(width >= 0) {
      double contentWidth = Math.max(0, width - insetsWidth);

      contentHeight = contentWidth / size.aspectRatio();
    }

    return insetsHeight + snapSizeY(contentHeight);
  }

  @Override
  protected void layoutChildren() {
    Insets insets = getInsets();
    double x = snapSpaceX(insets.getLeft());
    double y = snapSpaceY(insets.getTop());
    double width = Math.max(0, getWidth() - x - snapSpaceX(insets.getRight()));
    double height = Math.max(0, getHeight() - y - snapSpaceY(insets.getBottom()));

    layoutImage(imageView, x, y, width, height);
    layoutImage(transitionImageView, x, y, width, height);
  }

  private void layoutImage(ImageView view, double x, double y, double width, double height) {
    Image image = view.getImage();

    if(image != null && width > 0 && height > 0) {
      double fitWidth = width;
      double fitHeight = height;

      if(isPreserveRatio()) {
        double scale = Math.min(width / image.getWidth(), height / image.getHeight());

        fitWidth = image.getWidth() * scale;
        fitHeight = image.getHeight() * scale;
      }

      view.setFitWidth(fitWidth);
      view.setFitHeight(fitHeight);
      view.relocate(x + (width - fitWidth) / 2, y + (height - fitHeight) / 2);
    }
    else {
      view.resizeRelocate(x, y, 0, 0);
    }
  }
}
