package org.int4.fx.builders.menu;

import java.util.Objects;

import javafx.scene.Node;
import javafx.scene.control.CustomMenuItem;

import org.int4.fx.builders.common.AbstractMenuItemBuilder;
import org.int4.fx.builders.common.NodeBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link CustomMenuItem} instances.
 */
public final class CustomMenuItemBuilder extends AbstractMenuItemBuilder<CustomMenuItem, CustomMenuItemBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  public CustomMenuItemBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Sets the content of the custom menu item.
   * <p>
   * The default is {@code null}.
   *
   * @param content the content node, can be {@code null}
   * @return the fluent builder, never {@code null}Kava
   * @see CustomMenuItem#setContent(Node)
   */
  public CustomMenuItemBuilder content(Node content) {
    return apply(menuItem -> menuItem.setContent(content));
  }

  /**
   * Sets the content of the custom menu item from a builder.
   * <p>
   * The builder is completed when the menu item is built, using the active
   * build context.
   *
   * @param content a node builder, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code content} is {@code null}
   * @see CustomMenuItem#setContent(Node)
   */
  public CustomMenuItemBuilder content(NodeBuilder<?> content) {
    Objects.requireNonNull(content, "content");

    return apply(menuItem -> menuItem.setContent(content.build()));
  }

  /**
   * Sets whether the menu should hide when this item is clicked.
   * <p>
   * The default is {@code true}.
   *
   * @param hideOnClick whether to hide on click
   * @return the fluent builder, never {@code null}
   * @see CustomMenuItem#setHideOnClick(boolean)
   */
  public CustomMenuItemBuilder hideOnClick(boolean hideOnClick) {
    return apply(menuItem -> menuItem.setHideOnClick(hideOnClick));
  }

  @Override
  public final CustomMenuItem build(BuildContext context) {
    CustomMenuItem menuItem = new CustomMenuItem();

    return initialize(context, menuItem);
  }
}
