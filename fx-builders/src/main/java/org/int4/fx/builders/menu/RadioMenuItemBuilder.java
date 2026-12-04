package org.int4.fx.builders.menu;

import java.util.Objects;

import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

import org.int4.fx.builders.common.AbstractMenuItemBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link RadioMenuItem} instances.
 * <p>
 * This builder is for manually grouped radio items. Model-backed radio groups
 * are built separately.
 */
public final class RadioMenuItemBuilder extends AbstractMenuItemBuilder<RadioMenuItem, RadioMenuItemBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  public RadioMenuItemBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Sets whether the menu item is selected.
   * <p>
   * The default is {@code false}.
   *
   * @param selected whether the menu item is selected
   * @return the fluent builder, never {@code null}
   * @see RadioMenuItem#setSelected(boolean)
   */
  public RadioMenuItemBuilder selected(boolean selected) {
    return apply(menuItem -> menuItem.setSelected(selected));
  }

  /**
   * Assigns the menu item to a toggle group.
   * <p>
   * The default is {@code null}, meaning the item is not grouped.
   *
   * @param group the toggle group, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code group} is {@code null}
   * @see RadioMenuItem#setToggleGroup(ToggleGroup)
   */
  public RadioMenuItemBuilder toggleGroup(ToggleGroup group) {
    Objects.requireNonNull(group, "group");

    return apply(menuItem -> menuItem.setToggleGroup(group));
  }

  @Override
  public final RadioMenuItem build(BuildContext context) {
    RadioMenuItem menuItem = new RadioMenuItem();

    return initialize(context, menuItem);
  }
}
