package org.int4.fx.builders.common;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;

import org.int4.common.builder.AbstractOptionBuilder;
import org.int4.fx.builders.context.BuildContext;
import org.int4.fx.builders.context.BuildContexts;
import org.int4.fx.builders.internal.MenuItems;
import org.int4.fx.builders.spi.MenuItemBuildable;

/**
 * Base class for fluent builders that create menu items.
 * <p>
 * Subclasses create the concrete menu item and call
 * {@link #initialize(BuildContext, MenuItem)} so that all registered options are
 * applied under the build context that was active when the builder was invoked.
 *
 * @param <M> the menu item type being built
 * @param <B> the concrete builder type (self type)
 */
public abstract class AbstractMenuItemBuilder<M extends MenuItem, B extends AbstractMenuItemBuilder<M, B>> extends AbstractOptionBuilder<M, B> implements MenuItemBuildable<M> {

  /**
   * Constructs a new instance with the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  protected AbstractMenuItemBuilder(String... styleClasses) {
    style(styleClasses);
  }

  /**
   * Adds the given style classes to the menu item.
   * <p>
   * By default, only the item's standard JavaFX style classes are present,
   * plus any style classes supplied to the builder factory.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code styleClasses} is {@code null}
   * @see MenuItem#getStyleClass()
   */
  public final B style(String... styleClasses) {
    Objects.requireNonNull(styleClasses, "styleClasses");

    return apply(menuItem -> menuItem.getStyleClass().addAll(Arrays.asList(styleClasses)));
  }

  /**
   * Adds a style class provided by an observable value.
   * <p>
   * Whenever the observable value changes, the previously applied style class
   * is removed and the new one is added. By default no style provider is
   * attached.
   *
   * @param styleProvider an observable value providing a style class, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code styleProvider} is {@code null}
   * @see MenuItem#getStyleClass()
   */
  public final B styleProvider(ObservableValue<String> styleProvider) {
    Objects.requireNonNull(styleProvider, "styleProvider");

    return apply(menuItem -> styleProvider.subscribe(new Consumer<String>() {
      private String valueSet;

      @Override
      public void accept(String value) {
        if(valueSet != null) {
          menuItem.getStyleClass().remove(valueSet);

          valueSet = null;
        }
        if(value != null && !value.isBlank()) {
          valueSet = value;

          menuItem.getStyleClass().add(value);
        }
      }
    }));
  }

  /**
   * Sets the identifier of the menu item.
   * <p>
   * The default is {@code null}.
   *
   * @param id the identifier, can be {@code null}
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setId(String)
   */
  public final B id(String id) {
    return apply(menuItem -> menuItem.setId(id));
  }

  /**
   * Disables the menu item.
   *
   * @return the fluent builder, never {@code null}
   * @see #disable(boolean)
   */
  public final B disable() {
    return disable(true);
  }

  /**
   * Sets whether the menu item is disabled.
   * <p>
   * The default is {@code false}.
   *
   * @param disable whether to disable the menu item
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setDisable(boolean)
   */
  public final B disable(boolean disable) {
    return apply(menuItem -> menuItem.setDisable(disable));
  }

  /**
   * Binds the disabled state of the menu item to an observable value.
   * <p>
   * By default the disabled state is not bound.
   *
   * @param when an observable condition controlling the disabled state, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code when} is {@code null}
   * @see MenuItem#disableProperty()
   */
  public final B disable(ObservableValue<Boolean> when) {
    Objects.requireNonNull(when, "when");

    return apply(menuItem -> menuItem.disableProperty().bind(when));
  }

  /**
   * Binds the disabled state of the menu item to the negation of an observable
   * value.
   * <p>
   * By default the disabled state is not bound.
   *
   * @param when an observable condition controlling the enabled state, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code when} is {@code null}
   * @see MenuItem#disableProperty()
   */
  public final B enable(ObservableValue<Boolean> when) {
    Objects.requireNonNull(when, "when");

    return apply(menuItem -> menuItem.disableProperty().bind(when.map(value -> !value)));
  }

  /**
   * Sets whether the menu item is visible.
   * <p>
   * The default is {@code true}.
   *
   * @param visible whether the menu item is visible
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setVisible(boolean)
   */
  public final B visible(boolean visible) {
    return apply(menuItem -> menuItem.setVisible(visible));
  }

  /**
   * Binds the visibility of the menu item to an observable value.
   * <p>
   * By default the visibility is not bound.
   *
   * @param when an observable condition controlling visibility, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code when} is {@code null}
   * @see MenuItem#visibleProperty()
   */
  public final B visible(ObservableValue<Boolean> when) {
    Objects.requireNonNull(when, "when");

    return apply(menuItem -> menuItem.visibleProperty().bind(when));
  }

  /**
   * Sets the text of the menu item.
   * <p>
   * The default is an empty string.
   *
   * @param text the text, can be {@code null}
   * @return the fluent builder, never {@code null}
   * @see MenuItem#textProperty()
   */
  public final B text(String text) {
    return apply(menuItem -> menuItem.setText(text));
  }

  /**
   * Sets the action handler of the menu item.
   * <p>
   * By default no handler is installed.
   *
   * @param eventHandler the event handler, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code eventHandler} is {@code null}
   * @see MenuItem#setOnAction(EventHandler)
   */
  public final B onAction(EventHandler<ActionEvent> eventHandler) {
    Objects.requireNonNull(eventHandler, "eventHandler");

    return apply(menuItem -> menuItem.setOnAction(eventHandler));
  }

  /**
   * Sets the graphic of the menu item.
   * <p>
   * The default is {@code null}.
   *
   * @param graphic the graphic node, can be {@code null}
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setGraphic(Node)
   */
  public final B graphic(Node graphic) {
    return apply(menuItem -> menuItem.setGraphic(graphic));
  }

  /**
   * Sets the graphic of the menu item from a builder.
   * <p>
   * The builder is completed when the menu item is built, using the active
   * build context.
   *
   * @param graphic a node builder, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code graphic} is {@code null}
   * @see MenuItem#setGraphic(Node)
   */
  public final B graphic(NodeBuilder<?> graphic) {
    Objects.requireNonNull(graphic, "graphic");

    return apply(menuItem -> menuItem.setGraphic(graphic.build()));
  }

  /**
   * Sets the accelerator of the menu item.
   * <p>
   * The default is {@code null}.
   *
   * @param accelerator the accelerator, can be {@code null}
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setAccelerator(KeyCombination)
   */
  public final B accelerator(KeyCombination accelerator) {
    return apply(menuItem -> menuItem.setAccelerator(accelerator));
  }

  /**
   * Sets whether the menu item text should parse mnemonic markers.
   * <p>
   * The default is {@code true}.
   *
   * @param mnemonicParsing whether to parse mnemonics
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setMnemonicParsing(boolean)
   */
  public final B mnemonicParsing(boolean mnemonicParsing) {
    return apply(menuItem -> menuItem.setMnemonicParsing(mnemonicParsing));
  }

  /**
   * Sets user data associated with the menu item.
   * <p>
   * The default is {@code null}.
   *
   * @param userData user data, can be {@code null}
   * @return the fluent builder, never {@code null}
   * @see MenuItem#setUserData(Object)
   */
  public final B userData(Object userData) {
    return apply(menuItem -> menuItem.setUserData(userData));
  }

  /**
   * Resolves and applies the given menu items.
   *
   * @param items the values to add, cannot be {@code null}
   * @param setter a consumer applying the resolved items, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code items} or {@code setter} is {@code null}
   */
  protected final B applyItemsStrategy(Object[] items, BiConsumer<M, List<MenuItem>> setter) {
    Objects.requireNonNull(items, "items");
    Objects.requireNonNull(setter, "setter");

    return apply(menuItem -> MenuItems.apply(menuItem, items, list -> setter.accept(menuItem, list)));
  }

  /**
   * Applies all registered options to the given menu item.
   * <p>
   * If no context is supplied, the currently active build context is used.
   * All options are applied with that context as the active build context.
   *
   * @param parentContext a build context, can be {@code null}
   * @param instance the menu item to initialize, cannot be {@code null}
   * @return the initialized menu item, never {@code null}
   * @throws NullPointerException if {@code instance} is {@code null}
   */
  protected final M initialize(BuildContext parentContext, M instance) {
    Objects.requireNonNull(instance, "instance");

    BuildContext context = parentContext == null ? BuildContexts.activeContext() : parentContext;

    return BuildContexts.with(context, () -> initialize(instance));
  }
}
