/**
 * Fluent builders for JavaFX menus and menu items.
 * <p>
 * Menu items are not {@link javafx.scene.Node}s, so they use a separate builder
 * hierarchy from the node builders. {@link org.int4.fx.builders.menu.MenuBuilder}
 * and {@link org.int4.fx.builders.menu.MenuItemBuilder} are used through menu
 * item lists. Values are converted into menu items through the active
 * {@link org.int4.fx.builders.strategy.MenuItemsStrategy}.
 * <p>
 * A {@link javafx.scene.control.MenuBar} is a normal control and is built by
 * {@link org.int4.fx.builders.control.MenuBarBuilder}.
 * <p>
 * Example:
 * <pre>{@code
 * MenuBar menuBar = FX.menuBar("main")
 *   .menus(
 *     FX.menu().text("_File").items(
 *       FX.menuItem().text("Open").onAction(e -> open()),
 *       new SeparatorMenuItem(),
 *       FX.menuItem().text("Exit").onAction(e -> exit())
 *     )
 *   )
 *   .build();
 * }</pre>
 */
package org.int4.fx.builders.menu;
