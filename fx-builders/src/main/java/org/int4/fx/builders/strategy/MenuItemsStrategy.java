package org.int4.fx.builders.strategy;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.scene.control.MenuItem;

import org.int4.fx.builders.context.BuildStrategy;

/**
 * A strategy for converting values into JavaFX menu items.
 * <p>
 * The base strategy accepts {@link MenuItem} instances, skips {@code null}
 * values, and rejects any other value with an {@link IllegalArgumentException}.
 * Custom strategies decide how {@code null} values are handled.
 * <p>
 * A strategy can be supplied through a build context to support additional
 * input types:
 * <pre>{@code
 * Menu menu = FX.menu().items("Open", "Close")
 *   .build(BuildContext.of(myMenuItemsStrategy));
 * }</pre>
 */
public interface MenuItemsStrategy extends BuildStrategy<MenuItemsStrategy> {

  /**
   * The base menu item strategy.
   */
  MenuItemsStrategy BASE = (owner, items, setter) -> setter.accept(
    items.stream()
      .filter(Objects::nonNull)
      .map(MenuItemsStrategy::toMenuItem)
      .toList()
  );

  /**
   * Returns the base menu item strategy.
   *
   * @return the base strategy, never {@code null}
   */
  static MenuItemsStrategy base() {
    return BASE;
  }

  @Override
  default Class<MenuItemsStrategy> type() {
    return MenuItemsStrategy.class;
  }

  /**
   * Converts the given values to menu items and applies them.
   *
   * @param owner the menu or control receiving the items, cannot be {@code null}
   * @param items the values to convert, cannot be {@code null} but may contain
   *   {@code null} values
   * @param setter a consumer that applies the resulting items, cannot be
   *   {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu item
   */
  void apply(Object owner, List<Object> items, Consumer<List<MenuItem>> setter);

  private static MenuItem toMenuItem(Object item) {
    return switch(item) {
      case MenuItem menuItem -> menuItem;
      default -> throw new IllegalArgumentException("Unsupported menu item: " + item);
    };
  }
}
