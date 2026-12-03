package org.int4.fx.builders;

import java.util.Arrays;
import java.util.Objects;

import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;

import org.int4.fx.builders.menu.CheckMenuItemBuilder;
import org.int4.fx.builders.menu.CustomMenuItemBuilder;
import org.int4.fx.builders.menu.MenuBuilder;
import org.int4.fx.builders.menu.MenuItemBuilder;
import org.int4.fx.builders.menu.RadioButtonsBuilder;
import org.int4.fx.builders.menu.RadioMenuItemBuilder;

/**
 * Builder group for menus and menu items.
 */
public interface Menus {

  /**
   * The menus-only builder factory instance.
   */
  Menus MENUS = new Menus() {};

  /**
   * Creates a builder for a {@link Menu}.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   */
  default MenuBuilder menu(String... styleClasses) {
    return new MenuBuilder(styleClasses);
  }

  /**
   * Creates a builder for a {@link MenuItem}.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   */
  default MenuItemBuilder menuItem(String... styleClasses) {
    return new MenuItemBuilder(styleClasses);
  }

  /**
   * Creates a builder for a {@link CheckMenuItem}.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   */
  default CheckMenuItemBuilder checkMenuItem(String... styleClasses) {
    return new CheckMenuItemBuilder(styleClasses);
  }

  /**
   * Creates a builder for a manually grouped {@link RadioMenuItem}.
   * <p>
   * Model-backed radio groups are created separately.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   */
  default RadioMenuItemBuilder radioMenuItem(String... styleClasses) {
    return new RadioMenuItemBuilder(styleClasses);
  }

  /**
   * Creates a builder for a model-backed radio group.
   * <p>
   * The options are taken from the model's domain, which must provide an
   * {@link org.int4.fx.values.domain.IndexedView}. The group contributes a
   * contiguous block of radio menu items, preceded by a separator unless it is
   * the first item of the menu. The style classes are added to each radio menu
   * item in the group.
   *
   * @param styleClasses style classes added to each radio item, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if {@code styleClasses} or any element is {@code null}
   * @see RadioButtonsBuilder
   */
  default RadioButtonsBuilder radioButtons(String... styleClasses) {
    return new RadioButtonsBuilder(styleClasses);
  }

  /**
   * Creates a builder for a {@link CustomMenuItem}.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   */
  default CustomMenuItemBuilder customMenuItem(String... styleClasses) {
    return new CustomMenuItemBuilder(styleClasses);
  }

  /**
   * Creates a separator menu item.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a separator menu item, never {@code null}
   * @throws NullPointerException if {@code styleClasses} is {@code null}
   */
  default SeparatorMenuItem separatorMenuItem(String... styleClasses) {
    Objects.requireNonNull(styleClasses, "styleClasses");

    SeparatorMenuItem menuItem = new SeparatorMenuItem();

    menuItem.getStyleClass().addAll(Arrays.asList(styleClasses));

    return menuItem;
  }
}
