package org.int4.fx.builders.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import org.int4.fx.builders.context.BuildContexts;
import org.int4.fx.builders.spi.MenuItemBuildable;
import org.int4.fx.builders.spi.MenuItemGroup;
import org.int4.fx.builders.spi.MenuItemGroupBuildable;
import org.int4.fx.builders.strategy.MenuItemsStrategy;
import org.int4.fx.builders.strategy.MenusStrategy;

/**
 * Utilities for resolving menu items and menus.
 * <p>
 * Values are converted through the active {@link MenuItemsStrategy} or
 * {@link MenusStrategy}; menu builders are supported as inputs. Menu item
 * group builders are recognized as well and contribute a contiguous block of
 * items that is updated after the menu is built.
 */
public final class MenuItems {
  private static final Object GROUPS_PROPERTY = new Object();

  private MenuItems() {
  }

  /**
   * Resolves the given values and applies them as menu items.
   * <p>
   * Menu item builders are completed before the strategy runs. Group builders
   * contribute a separator anchor and may add items later; the separator is
   * hidden by the group when it has no items or is the first visible part of
   * the menu. Groups are installed after the setter has applied the initial
   * items, replacing any groups installed by an earlier call.
   *
   * @param owner the menu or control receiving the items, cannot be {@code null}
   * @param items the values to resolve, cannot be {@code null}
   * @param setter a consumer applying the resulting items, cannot be {@code null}
   * @throws NullPointerException if {@code owner}, {@code items} or {@code setter} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu item
   */
  public static void apply(Object owner, Object[] items, Consumer<List<MenuItem>> setter) {
    Objects.requireNonNull(owner, "owner");
    Objects.requireNonNull(items, "items");
    Objects.requireNonNull(setter, "setter");

    List<Object> resolved = Arrays.stream(items).map(MenuItems::resolveBuilder).toList();
    boolean hasGroups = resolved.stream().anyMatch(MenuItemGroupBuildable.class::isInstance);

    disposeGroups(owner);

    if(!hasGroups) {
      applyStrategy(owner, resolved, setter);

      return;
    }

    List<MenuItem> result = new ArrayList<>();
    List<MenuItemGroup> groups = new ArrayList<>();

    for(Object item : resolved) {
      if(item instanceof MenuItemGroupBuildable buildable) {
        MenuItemGroup group = buildable.buildGroup();
        SeparatorMenuItem separator = group.separator();

        if(separator != null) {
          result.add(separator);
        }

        groups.add(group);
        result.addAll(group.items());
      }
      else {
        applyStrategy(owner, Collections.singletonList(item), result::addAll);
      }
    }

    setter.accept(result);
    installGroups(owner, groups);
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

  private static void applyStrategy(Object owner, List<Object> items, Consumer<List<MenuItem>> setter) {
    BuildContexts.activeContext()
      .resolve(MenuItemsStrategy::base)
      .apply(owner, items, setter);
  }

  private static void installGroups(Object owner, List<MenuItemGroup> groups) {
    if(groups.isEmpty() || !(owner instanceof EventTarget eventTarget)) {
      return;
    }

    ObservableList<MenuItem> target = targetItems(owner);

    if(target == null) {
      return;
    }

    for(MenuItemGroup group : groups) {
      group.install(eventTarget, target);
    }

    rememberGroups(owner, groups);
  }

  private static void disposeGroups(Object owner) {
    ObservableMap<Object, Object> properties = propertiesOf(owner);

    if(properties != null) {
      Object groups = properties.remove(GROUPS_PROPERTY);

      if(groups instanceof List<?> list) {
        for(Object group : list) {
          ((MenuItemGroup)group).dispose();
        }
      }
    }
  }

  private static void rememberGroups(Object owner, List<MenuItemGroup> groups) {
    ObservableMap<Object, Object> properties = propertiesOf(owner);

    if(properties != null) {
      properties.put(GROUPS_PROPERTY, List.copyOf(groups));
    }
  }

  private static ObservableList<MenuItem> targetItems(Object owner) {
    return switch(owner) {
      case Menu menu -> menu.getItems();
      case MenuButton button -> button.getItems();
      default -> null;
    };
  }

  private static ObservableMap<Object, Object> propertiesOf(Object owner) {
    return switch(owner) {
      case MenuItem item -> item.getProperties();
      case Node node -> node.getProperties();
      default -> null;
    };
  }

  private static Object resolveBuilder(Object item) {
    return item instanceof MenuItemBuildable<?> builder ? builder.build() : item;
  }
}
