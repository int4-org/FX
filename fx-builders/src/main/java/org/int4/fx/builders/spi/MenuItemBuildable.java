package org.int4.fx.builders.spi;

import javafx.scene.control.MenuItem;

/**
 * Marker for builders that create menu items.
 * <p>
 * Custom builders can implement this interface or extend
 * {@link org.int4.fx.builders.common.AbstractMenuItemBuilder}.
 *
 * @param <M> the menu item type
 */
public interface MenuItemBuildable<M extends MenuItem> extends Buildable<M> {
}
