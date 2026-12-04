package org.int4.fx.builders.menu;

import java.util.Objects;

import javafx.scene.control.CheckMenuItem;

import org.int4.fx.builders.common.AbstractMenuItemBuilder;
import org.int4.fx.builders.context.BuildContext;
import org.int4.fx.values.model.BooleanModel;

/**
 * Builder for {@link CheckMenuItem} instances.
 */
public final class CheckMenuItemBuilder extends AbstractMenuItemBuilder<CheckMenuItem, CheckMenuItemBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   */
  public CheckMenuItemBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Selects the menu item.
   * <p>
   * The default is not selected.
   *
   * @return the fluent builder, never {@code null}
   * @see CheckMenuItem#selectedProperty()
   */
  public CheckMenuItemBuilder selected() {
    return selected(true);
  }

  /**
   * Sets whether the menu item is selected.
   * <p>
   * The default is {@code false}.
   *
   * @param selected whether the menu item is selected
   * @return the fluent builder, never {@code null}
   * @see CheckMenuItem#setSelected(boolean)
   */
  public CheckMenuItemBuilder selected(boolean selected) {
    return apply(menuItem -> menuItem.setSelected(selected));
  }

  /**
   * Links the selected state of the menu item to a {@link BooleanModel}.
   * <p>
   * Inapplicable models hide the menu item. By default no model is linked.
   *
   * @param model the model to link, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code model} is {@code null}
   * @see CheckMenuItem#selectedProperty()
   */
  public CheckMenuItemBuilder model(BooleanModel model) {
    Objects.requireNonNull(model, "model");

    return apply(menuItem -> {

      /*
       * Distinguishes model-originated changes from user-originated ones, much
       * like ModelLinker's Origin (MODEL vs CONTROL) mechanism. Model-driven
       * updates must not be echoed back to the model as user input, which would
       * otherwise "repair" an invalid or inapplicable model from the UI.
       */

      boolean[] updating = {false};

      model.subscribe(() -> {
        if(!updating[0]) {
          updating[0] = true;

          try {
            menuItem.setSelected(Boolean.TRUE.equals(model.getValue()));
          }
          finally {
            updating[0] = false;
          }
        }
      });

      menuItem.selectedProperty().addListener((observable, oldValue, newValue) -> {
        if(!updating[0]) {
          model.set(newValue);
        }
      });

      menuItem.setSelected(Boolean.TRUE.equals(model.getValue()));
      menuItem.visibleProperty().bind(model.applicable());
    });
  }

  @Override
  public final CheckMenuItem build(BuildContext context) {
    CheckMenuItem menuItem = new CheckMenuItem();

    return initialize(context, menuItem);
  }
}
