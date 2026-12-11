package org.int4.fx.controls;

import org.int4.fx.builders.CoreFX;

/**
 * Composite entry point for the core JavaFX builders and the extra controls
 * provided by this library.
 * <p>
 * {@link #FX} is the all-in-one factory, combining {@link CoreFX} and
 * {@link Extras}. Use {@link Extras#EXTRAS} when only the extra-control
 * builders are needed.
 */
public interface FullFX extends CoreFX, Extras {

  /**
   * The complete builder factory instance, including core builders and custom
   * controls.
   * <p>
   * Import this field statically to access the builder methods:
   * <pre>{@code
   * import static org.int4.fx.controls.FullFX.FX;
   *
   * FX.imageRegion("thumbnail").build();
   * }</pre>
   */
  FullFX FX = new FullFX() {};
}
