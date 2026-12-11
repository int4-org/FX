package org.int4.fx.controls.image;

import javafx.scene.image.Image;

import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link ImageRegion} instances.
 */
public final class ImageRegionBuilder extends AbstractImageRegionBuilder<ImageRegion, ImageRegionBuilder> {

  /**
   * Creates a new builder with the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if {@code styleClasses} is {@code null}
   */
  public ImageRegionBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Sets the image to show.
   * <p>
   * The default is {@code null}.
   *
   * @param image the image, may be {@code null}
   * @return the fluent builder, never {@code null}
   * @see ImageRegion#setImage(Image)
   */
  public ImageRegionBuilder image(Image image) {
    return apply(c -> c.setImage(image));
  }

  @Override
  public ImageRegion build(BuildContext context) {
    return initialize(context, new ImageRegion());
  }
}
