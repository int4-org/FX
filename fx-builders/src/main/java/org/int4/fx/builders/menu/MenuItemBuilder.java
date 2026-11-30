package org.int4.fx.builders.menu;

import javafx.scene.control.MenuItem;

import org.int4.fx.builders.common.AbstractMenuItemBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link MenuItem} instances.
 */
public final class MenuItemBuilder extends AbstractMenuItemBuilder<MenuItem, MenuItemBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  public MenuItemBuilder(String... styleClasses) {
    super(styleClasses);
  }

  @Override
  public final MenuItem build(BuildContext context) {
    MenuItem menuItem = new MenuItem();

    return initialize(context, menuItem);
  }
}
