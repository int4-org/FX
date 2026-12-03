package org.int4.fx.builders.spi;

/**
 * Marker for builders that contribute a managed group of menu items.
 * <p>
 * Menu item resolution recognizes implementations of this interface in
 * addition to single item builders. A group is inserted as one block and may
 * update its own items after the menu is built.
 */
public interface MenuItemGroupBuildable {

  /**
   * Builds the menu item group.
   *
   * @return the menu item group, never {@code null}
   */
  MenuItemGroup buildGroup();
}
