package org.int4.fx.builders.control;

import java.util.Objects;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.MenuButton;

import org.int4.fx.builders.common.NodeEventHandler;
import org.int4.fx.builders.internal.MenuItems;

/**
 * Builder for {@link MenuButton} instances.
 */
public final class MenuButtonBuilder extends AbstractButtonBaseBuilder<MenuButton, MenuButtonBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public MenuButtonBuilder(String... styleClasses) {
    super(MenuButton::new, styleClasses);
  }

  /**
   * Configures the menu button with the given items.
   * <p>
   * Values may be {@link javafx.scene.control.MenuItem} instances, menu
   * builders, or any other values supported by the active
   * {@link org.int4.fx.builders.strategy.MenuItemsStrategy}.
   * {@code null} elements are passed to the strategy; the base strategy skips them.
   * <p>
   * A model-backed radio group builder such as {@code FX.radioButtons()}
   * contributes a contiguous block of items that is updated in place. The
   * block is preceded by a separator unless it is the first item.
   * <p>
   * Values are resolved when the menu button is built; a value that cannot be
   * resolved to a menu item causes the build to fail with an
   * {@link IllegalArgumentException}.
   * <p>
   * By default the menu button has no items.
   *
   * @param items the values to add, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   * @see MenuButton#getItems()
   */
  public MenuButtonBuilder items(Object... items) {
    Objects.requireNonNull(items, "items");

    return apply(button -> MenuItems.apply(button, items, button.getItems()::setAll));
  }

  /**
   * Creates the menu button with the given items.
   * <p>
   * This is a convenience for {@code items(items).build()}.
   *
   * @param items the values to add, cannot be {@code null}
   * @return the created menu button, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   * @throws IllegalArgumentException if a value cannot be converted to a menu item
   * @see #items(Object...)
   */
  public MenuButton with(Object... items) {
    return items(items).build();
  }

  /**
   * Sets the handler invoked when the menu button is about to be shown.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnShowing(EventHandler)
   */
  public MenuButtonBuilder onShowing(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnShowing(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu button is about to be shown, providing
   * both the menu button and the event to the handler.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnShowing(EventHandler)
   */
  public MenuButtonBuilder onShowing(NodeEventHandler<MenuButton, Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnShowing(e -> eventHandler.handle(c, e)));
  }

  /**
   * Sets the handler invoked when the menu button is shown.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnShown(EventHandler)
   */
  public MenuButtonBuilder onShown(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnShown(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu button is shown, providing both the
   * menu button and the event to the handler.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnShown(EventHandler)
   */
  public MenuButtonBuilder onShown(NodeEventHandler<MenuButton, Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnShown(e -> eventHandler.handle(c, e)));
  }

  /**
   * Sets the handler invoked when the menu button is about to be hidden.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnHiding(EventHandler)
   */
  public MenuButtonBuilder onHiding(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnHiding(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu button is about to be hidden,
   * providing both the menu button and the event to the handler.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnHiding(EventHandler)
   */
  public MenuButtonBuilder onHiding(NodeEventHandler<MenuButton, Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnHiding(e -> eventHandler.handle(c, e)));
  }

  /**
   * Sets the handler invoked when the menu button is hidden.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnHidden(EventHandler)
   */
  public MenuButtonBuilder onHidden(EventHandler<Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnHidden(eventHandler));
  }

  /**
   * Sets the handler invoked when the menu button is hidden, providing both the
   * menu button and the event to the handler.
   *
   * @param eventHandler the event handler to set, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuButton#setOnHidden(EventHandler)
   */
  public MenuButtonBuilder onHidden(NodeEventHandler<MenuButton, Event> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(c -> c.setOnHidden(e -> eventHandler.handle(c, e)));
  }
}