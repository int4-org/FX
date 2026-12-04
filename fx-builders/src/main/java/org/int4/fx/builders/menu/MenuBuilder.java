package org.int4.fx.builders.menu;

import java.util.Objects;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.Menu;

import org.int4.fx.builders.common.AbstractMenuItemBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link Menu} instances.
 */
public final class MenuBuilder extends AbstractMenuItemBuilder<Menu, MenuBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  public MenuBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Configures the menu with the given items.
   * <p>
   * Values may be {@link javafx.scene.control.MenuItem} instances, menu
   * builders, or any other values supported by the active
   * {@link org.int4.fx.builders.strategy.MenuItemsStrategy}.
   * {@code null} elements are passed to the strategy; the base strategy skips them.
   * <p>
   * A model-backed radio group builder such as {@code FX.radioButtons()}
   * contributes a contiguous block of items that is updated in place. The
   * block is preceded by a separator unless it is the first part of the menu.
   * <p>
   * Values are resolved when the menu is built; a value that cannot be resolved
   * to a menu item causes the build to fail with an
   * {@link IllegalArgumentException}.
   * <p>
   * By default the menu has no items.
   *
   * @param items the values to add, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   * @see Menu#getItems()
   */
  public MenuBuilder items(Object... items) {
    return applyItemsStrategy(items, (menu, list) -> menu.getItems().setAll(list));
  }

  /**
   * Creates the menu with the given items.
   * <p>
   * This is a convenience for {@code items(items).build()}.
   *
   * @param items the values to add, cannot be {@code null}
   * @return the created menu, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu item
   * @see #items(Object...)
   */
  public Menu with(Object... items) {
    return items(items).build();
  }

  /**
   * Sets the handler invoked when the menu is about to be shown.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see Menu#setOnShowing(EventHandler)
   */
  public final MenuBuilder onShowing(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(menu -> menu.setOnShowing(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu is shown.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see Menu#setOnShown(EventHandler)
   */
  public final MenuBuilder onShown(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(menu -> menu.setOnShown(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu is about to be hidden.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see Menu#setOnHiding(EventHandler)
   */
  public final MenuBuilder onHiding(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(menu -> menu.setOnHiding(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu is hidden.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see Menu#setOnHidden(EventHandler)
   */
  public final MenuBuilder onHidden(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(menu -> menu.setOnHidden(eventHandler));
  }

  @Override
  public final Menu build(BuildContext context) {
    Menu menu = new Menu();

    return initialize(context, menu);
  }
}
