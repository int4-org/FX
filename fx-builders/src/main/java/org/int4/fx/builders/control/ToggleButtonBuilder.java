package org.int4.fx.builders.control;

import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

/**
 * Builder for {@link ToggleButton} instances.
 */
public final class ToggleButtonBuilder extends AbstractButtonBaseBuilder<ToggleButton, ToggleButtonBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public ToggleButtonBuilder(String... styleClasses) {
    super(ToggleButton::new, styleClasses);
  }

  /**
   * Marks the toggle button as selected.
   * <p>
   * The default is not selected.
   *
   * @return the fluent builder, never {@code null}
   * @see ToggleButton#selectedProperty()
   */
  public ToggleButtonBuilder selected() {
    return apply(c -> c.setSelected(true));
  }

  /**
   * Assigns the toggle button to a toggle group.
   * <p>
   * The default is {@code null}, meaning the button is not grouped.
   *
   * @param group the toggle group, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @see ToggleButton#setToggleGroup(ToggleGroup)
   */
  public ToggleButtonBuilder toggleGroup(ToggleGroup group) {
    return apply(c -> c.setToggleGroup(group));
  }
}