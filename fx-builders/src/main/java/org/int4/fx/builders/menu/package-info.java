/**
 * Fluent builders for JavaFX menus and menu items.
 * <p>
 * Menu items are not {@link javafx.scene.Node}s, so they use a separate builder
 * hierarchy from the node builders. {@link org.int4.fx.builders.menu.MenuBuilder},
 * {@link org.int4.fx.builders.menu.MenuItemBuilder},
 * {@link org.int4.fx.builders.menu.CheckMenuItemBuilder},
 * {@link org.int4.fx.builders.menu.RadioMenuItemBuilder},
 * {@link org.int4.fx.builders.menu.RadioButtonsBuilder} and
 * {@link org.int4.fx.builders.menu.CustomMenuItemBuilder} are used through menu
 * item lists. Values are converted into menu items through the active
 * {@link org.int4.fx.builders.strategy.MenuItemsStrategy}.
 * <p>
 * Model-backed radio groups are built with
 * {@link org.int4.fx.builders.menu.RadioButtonsBuilder}. Their options are
 * taken from the {@link org.int4.fx.values.domain.IndexedView} of the model's
 * domain. A group contributes a contiguous block of radio items, preceded by a
 * separator unless it is the first part of the menu, and updates its block when
 * the menu is shown.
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
 *       FX.separatorMenuItem(),
 *       FX.menuItem().text("Exit").onAction(e -> exit())
 *     )
 *   )
 *   .build();
 * }</pre>
 */
package org.int4.fx.builders.menu;
