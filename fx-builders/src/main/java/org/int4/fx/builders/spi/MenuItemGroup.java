package org.int4.fx.builders.spi;

import java.util.List;

import javafx.collections.ObservableList;
import javafx.event.EventTarget;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

/**
 * A contiguous group of menu items that is managed after it is built.
 * <p>
 * A group contributes an initial list of items, preceded by a separator that
 * anchors the group within the menu. The separator is inserted even when the
 * group currently contributes no items, so later updates have a stable
 * position. The group hides the separator while it has no visible items or when
 * it is the first visible part of the menu.
 * <p>
 * The group is installed after the initial items have been placed in the menu;
 * later updates replace only the group's own block and leave all other menu
 * items untouched.
 */
public interface MenuItemGroup {

  /**
   * Returns the currently contributed items.
   * <p>
   * The returned list is used for the initial layout of the menu. After the
   * group is installed, callers should treat the list as a snapshot.
   *
   * @return the currently contributed items, never {@code null}
   */
  List<MenuItem> items();

  /**
   * Returns the separator that anchors this group.
   * <p>
   * The separator is always inserted by the menu layout, initially hidden. The
   * group makes it visible when it contributes items and is not the first
   * visible part of the menu.
   *
   * @return the leading separator, can be {@code null}
   */
  SeparatorMenuItem separator();

  /**
   * Installs this group on the given owner and item list.
   * <p>
   * Any items currently returned by {@link #items()} must already be present in
   * the target list; this method only attaches lifecycle handling and prepares
   * later updates.
   *
   * @param owner the menu or menu button that owns the items, cannot be {@code null}
   * @param target the mutable item list of the owner, cannot be {@code null}
   * @throws NullPointerException if any argument is {@code null}
   */
  void install(EventTarget owner, ObservableList<MenuItem> target);

  /**
   * Detaches this group from its owner and releases its subscriptions.
   */
  void dispose();
}
