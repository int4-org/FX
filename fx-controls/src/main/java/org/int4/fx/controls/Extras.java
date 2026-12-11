package org.int4.fx.controls;

import org.int4.fx.builders.CoreFX;
import org.int4.fx.controls.image.ImageRegion;
import org.int4.fx.controls.image.ImageRegionBuilder;
import org.int4.fx.controls.image.ImageSourceRegion;
import org.int4.fx.controls.image.ImageSourceRegionBuilder;
import org.int4.fx.controls.validation.ValidationMarkerPane;
import org.int4.fx.controls.validation.ValidationMarkerPaneBuilder;

/**
 * Builder group for the extra controls provided by this library.
 * <p>
 * This is a mixin interface used to compose custom FX entry points. The
 * all-in-one factory including these controls is {@link FullFX#FX}, and the
 * extras-only instance is {@link #EXTRAS}. See {@link CoreFX} for shared
 * builder conventions and build-context behavior.
 */
public interface Extras {

  /**
   * The extras-only builder factory instance.
   */
  Extras EXTRAS = new Extras() {};

  /**
   * Creates a builder for a {@link ResizablePane}, initialising it with the
   * given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   * @see ResizablePane
   */
  default ResizablePaneBuilder resizablePane(String... styleClasses) {
    return ResizablePane.of(styleClasses);
  }

  /**
   * Creates a builder for an {@link ImageRegion}, initialising it with the
   * given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   * @see ImageRegion
   */
  default ImageRegionBuilder imageRegion(String... styleClasses) {
    return ImageRegion.of(styleClasses);
  }

  /**
   * Creates a builder for an {@link ImageSourceRegion}, initialising it with
   * the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   * @see ImageSourceRegion
   */
  default ImageSourceRegionBuilder imageSourceRegion(String... styleClasses) {
    return ImageSourceRegion.of(styleClasses);
  }

  /**
   * Creates a builder for a {@link ValidationMarkerPane}, initialising it with
   * the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   * @see ValidationMarkerPane
   */
  default ValidationMarkerPaneBuilder validationMarkerPane(String... styleClasses) {
    return ValidationMarkerPane.of(styleClasses);
  }
}
