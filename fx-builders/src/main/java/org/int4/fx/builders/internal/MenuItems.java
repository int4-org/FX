package org.int4.fx.builders.internal;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

import org.int4.fx.builders.context.BuildContexts;
import org.int4.fx.builders.spi.MenuItemBuildable;
import org.int4.fx.builders.strategy.MenuItemsStrategy;
import org.int4.fx.builders.strategy.MenusStrategy;

/**
 * Utilities for resolving menu items and menus.
 * <p>
 * Values are converted through the active {@link MenuItemsStrategy} or
 * {@link MenusStrategy}; menu builders are supported as inputs.
 */
public final class MenuItems {

  private MenuItems() {
  }

  /**
   * Resolves the given values and applies them as menu items.
   *
   * @param owner the menu or control receiving the items, cannot be {@code null}
   * @param items the values to resolve, cannot be {@code null}
   * @param setter a consumer applying the resulting items, cannot be {@code null}
   * @throws NullPointerException if {@code items} or {@code setter} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu item
   */
  public static void apply(Object owner, Object[] items, Consumer<List<MenuItem>> setter) {
    Objects.requireNonNull(items, "items");
    Objects.requireNonNull(setter, "setter");

    BuildContexts.activeContext()
      .resolve(MenuItemsStrategy::base)
      .apply(
        owner,
        Arrays.stream(items).map(MenuItems::resolveBuilder).toList(),
        setter
      );
  }

  /**
   * Resolves the given values and applies them as menus.
   *
   * @param owner the menu bar receiving the menus, cannot be {@code null}
   * @param menus the values to resolve, cannot be {@code null}
   * @param setter a consumer applying the resulting menus, cannot be {@code null}
   * @throws NullPointerException if {@code menus} or {@code setter} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu
   */
  public static void applyMenus(MenuBar owner, Object[] menus, Consumer<List<Menu>> setter) {
    Objects.requireNonNull(menus, "menus");
    Objects.requireNonNull(setter, "setter");

    BuildContexts.activeContext()
      .resolve(MenusStrategy::base)
      .apply(
        owner,
        Arrays.stream(menus).map(MenuItems::resolveBuilder).toList(),
        setter
      );
  }

  private static Object resolveBuilder(Object item) {
    return item instanceof MenuItemBuildable<?> builder ? builder.build() : item;
  }
}
