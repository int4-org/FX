package org.int4.fx.controls.image;

import javafx.scene.image.Image;
import javafx.util.Subscription;

import org.int4.fx.controls.image.source.ImageSize;

/**
 * A layout friendly region that shows a direct {@link Image}.
 * <p>
 * This is a better behaved alternative to using an {@link javafx.scene.image.ImageView}
 * directly in a layout.
 * <p>
 * An image that is still loading is not shown until it is fully loaded; if it
 * fails to load, the region remains empty. The preferred size is updated from
 * the image's dimensions once it is available.
 */
public class ImageRegion extends AbstractImageRegion {
  private Image observedImage;
  private Subscription imageSubscription = Subscription.EMPTY;

  /**
   * Creates a builder for an {@link ImageRegion}, initialising it with the
   * given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   */
  public static ImageRegionBuilder of(String... styleClasses) {
    return new ImageRegionBuilder(styleClasses);
  }

  /**
   * Creates an empty image region.
   */
  public ImageRegion() {}

  /**
   * Creates an image region showing the given image.
   *
   * @param image the image, may be {@code null}
   */
  public ImageRegion(Image image) {
    setImage(image);
  }

  /**
   * Sets the image to show.
   * <p>
   * If the image is still loading, it is shown once fully loaded. If it fails
   * to load, the region is cleared. The preferred size is updated to the
   * image's dimensions when it is non-null and fully loaded.
   *
   * @param image the image, may be {@code null}
   */
  public final void setImage(Image image) {
    detach();

    observedImage = image;

    if(needsObservation(image)) {
      attach(image);
    }

    refresh();
  }

  private void refresh() {
    Image image = observedImage;

    if(!isComplete(image)) {
      setPreferredSize(null);
      clearImage();

      if(image != null && (image.isError() || image.getProgress() >= 1)) {
        detach();
      }

      return;
    }

    setPreferredSize(new ImageSize((int)Math.round(image.getWidth()), (int)Math.round(image.getHeight())));

    if(getImage() != image) {
      showImage(image);
    }

    detach();
  }

  private static boolean needsObservation(Image image) {
    return image != null && !image.isError() && image.getProgress() < 1;
  }

  private static boolean isComplete(Image image) {
    return image != null
      && !image.isError()
      && image.getProgress() >= 1
      && image.getWidth() > 0
      && image.getHeight() > 0;
  }

  private void attach(Image image) {
    imageSubscription = image.progressProperty().subscribe(this::refresh)
      .and(image.errorProperty().subscribe(this::refresh));
  }

  private void detach() {
    imageSubscription.unsubscribe();
    imageSubscription = Subscription.EMPTY;
  }
}
