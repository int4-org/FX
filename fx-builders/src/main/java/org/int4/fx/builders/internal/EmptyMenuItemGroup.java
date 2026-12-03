package org.int4.fx.builders.internal;

import java.util.List;

import javafx.collections.ObservableList;
import javafx.event.EventTarget;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import org.int4.fx.builders.spi.MenuItemGroup;

/**
 * An empty menu item group that contributes no items and has no lifecycle.
 */
public final class EmptyMenuItemGroup implements MenuItemGroup {

  /**
   * The shared empty group instance.
   */
  public static final EmptyMenuItemGroup INSTANCE = new EmptyMenuItemGroup();

  private EmptyMenuItemGroup() {
  }

  @Override
  public List<MenuItem> items() {
    return List.of();
  }

  @Override
  public SeparatorMenuItem separator() {
    return null;
  }

  @Override
  public void install(EventTarget owner, ObservableList<MenuItem> target) {
  }

  @Override
  public void dispose() {
  }
}
