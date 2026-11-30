package org.int4.fx.builders;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;

import org.int4.fx.builders.menu.MenuBuilder;
import org.int4.fx.builders.menu.MenuItemBuilder;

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
}
