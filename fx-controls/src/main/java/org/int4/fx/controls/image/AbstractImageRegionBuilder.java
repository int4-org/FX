package org.int4.fx.controls.image;

import java.util.Objects;

import javafx.geometry.Orientation;
import javafx.util.Duration;

import org.int4.fx.builders.common.AbstractRegionBuilder;

/**
 * Base class for builders of {@link AbstractImageRegion} instances.
 *
 * @param <T> the concrete image region type
 * @param <B> the concrete builder type
 */
public abstract class AbstractImageRegionBuilder<T extends AbstractImageRegion, B extends AbstractImageRegionBuilder<T, B>>
  extends AbstractRegionBuilder<T, B> {

  /**
   * Creates a new builder with the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if {@code styleClasses} is {@code null}
   */
  protected AbstractImageRegionBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Sets whether the image aspect ratio is preserved.
   * <p>
   * The default is {@code true}.
   *
   * @param preserveRatio {@code true} to preserve the aspect ratio
   * @return the fluent builder, never {@code null}
   * @see AbstractImageRegion#setPreserveRatio(boolean)
   */
  public final B preserveRatio(boolean preserveRatio) {
    return apply(c -> c.setPreserveRatio(preserveRatio));
  }

  /**
   * Sets the content bias.
   * <p>
   * The default is {@link Orientation#HORIZONTAL}.
   *
   * @param contentBias the content bias, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code contentBias} is {@code null}
   * @see AbstractImageRegion#setContentBias(Orientation)
   */
  public final B contentBias(Orientation contentBias) {
    Objects.requireNonNull(contentBias, "contentBias");

    return apply(c -> c.setContentBias(contentBias));
  }

  /**
   * Sets the fade-in duration.
   * <p>
   * The default is 200 milliseconds.
   *
   * @param duration the duration, may be {@code null} to disable fade-in
   * @return the fluent builder, never {@code null}
   * @see AbstractImageRegion#setFadeInDuration(Duration)
   */
  public final B fadeInDuration(Duration duration) {
    return apply(c -> c.setFadeInDuration(duration));
  }

  /**
   * Sets the cross-fade duration.
   * <p>
   * The default is 200 milliseconds.
   *
   * @param duration the duration, may be {@code null} to disable cross-fade
   * @return the fluent builder, never {@code null}
   * @see AbstractImageRegion#setCrossFadeDuration(Duration)
   */
  public final B crossFadeDuration(Duration duration) {
    return apply(c -> c.setCrossFadeDuration(duration));
  }
}
