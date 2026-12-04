package org.int4.fx.builders.control;

import java.util.Objects;

import javafx.scene.control.MenuBar;

import org.int4.fx.builders.common.AbstractControlBuilder;
import org.int4.fx.builders.internal.MenuItems;

/**
 * Builder for {@link MenuBar} instances.
 */
public final class MenuBarBuilder extends AbstractControlBuilder<MenuBar, MenuBarBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public MenuBarBuilder(String... styleClasses) {
    super(MenuBar::new, styleClasses);
  }

  /**
   * Configures the menu bar with the given menus.
   * <p>
   * Values may be {@link javafx.scene.control.Menu} instances, menu builders,
   * or any other values supported by the active
   * {@link org.int4.fx.builders.strategy.MenusStrategy}.
   * {@code null} elements are passed to the strategy; the base strategy skips them.
   * <p>
   * Values are resolved when the menu bar is built; a value that cannot be
   * resolved to a menu causes the build to fail with an
   * {@link IllegalArgumentException}.
   * <p>
   * By default the menu bar has no menus.
   *
   * @param menus the values to add, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code menus} is {@code null}
   * @see MenuBar#getMenus()
   */
  public MenuBarBuilder menus(Object... menus) {
    Objects.requireNonNull(menus, "menus");

    return apply(menuBar -> MenuItems.applyMenus(menuBar, menus, menuBar.getMenus()::setAll));
  }

  /**
   * Creates the menu bar with the given menus.
   * <p>
   * This is a convenience for {@code menus(menus).build()}.
   *
   * @param menus the values to add, cannot be {@code null}
   * @return the created menu bar, never {@code null}
   * @throws NullPointerException if {@code menus} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu
   * @see #menus(Object...)
   */
  public MenuBar with(Object... menus) {
    return menus(menus).build();
  }

  /**
   * Enables use of the system menu bar when possible.
   *
   * @return the fluent builder, never {@code null}
   * @see #useSystemMenuBar(boolean)
   */
  public MenuBarBuilder useSystemMenuBar() {
    return useSystemMenuBar(true);
  }

  /**
   * Sets whether the menu bar should use the system menu bar when possible.
   * <p>
   * The default is {@code false}.
   *
   * @param useSystemMenuBar whether to use the system menu bar
   * @return the fluent builder, never {@code null}
   * @see MenuBar#setUseSystemMenuBar(boolean)
   */
  public MenuBarBuilder useSystemMenuBar(boolean useSystemMenuBar) {
    return apply(menuBar -> menuBar.setUseSystemMenuBar(useSystemMenuBar));
  }
}
