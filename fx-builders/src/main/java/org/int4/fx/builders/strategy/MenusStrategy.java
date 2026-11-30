package org.int4.fx.builders.strategy;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;

import org.int4.fx.builders.context.BuildStrategy;

/**
 * A strategy for converting values into JavaFX menus for a {@link MenuBar}.
 * <p>
 * The base strategy accepts {@link Menu} instances, skips {@code null} values,
 * and rejects any other value with an {@link IllegalArgumentException}.
 * Custom strategies decide how {@code null} values are handled.
 * <p>
 * A strategy can be supplied through a build context to support additional
 * input types:
 * <pre>{@code
 * MenuBar menuBar = FX.menuBar().menus("File", "Edit")
 *   .build(BuildContext.of(myMenusStrategy));
 * }</pre>
 */
public interface MenusStrategy extends BuildStrategy<MenusStrategy> {

  /**
   * The base menus strategy.
   */
  MenusStrategy BASE = (owner, menus, setter) -> setter.accept(
    menus.stream()
      .filter(Objects::nonNull)
      .map(MenusStrategy::toMenu)
      .toList()
  );

  /**
   * Returns the base menus strategy.
   *
   * @return the base strategy, never {@code null}
   */
  static MenusStrategy base() {
    return BASE;
  }

  @Override
  default Class<MenusStrategy> type() {
    return MenusStrategy.class;
  }

  /**
   * Converts the given values to menus and applies them.
   *
   * @param owner the menu bar receiving the menus, cannot be {@code null}
   * @param menus the values to convert, cannot be {@code null} but may contain
   *   {@code null} values
   * @param setter a consumer that applies the resulting menus, cannot be
   *   {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu
   */
  void apply(MenuBar owner, List<Object> menus, Consumer<List<Menu>> setter);

  private static Menu toMenu(Object menu) {
    return switch(menu) {
      case Menu value -> value;
      default -> throw new IllegalArgumentException("Unsupported menu: " + menu);
    };
  }
}
