package org.int4.fx.builders.menu;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.int4.fx.builders.internal.EmptyMenuItemGroup;
import org.int4.fx.builders.internal.RadioButtonGroup;
import org.int4.fx.builders.spi.MenuItemGroup;
import org.int4.fx.builders.spi.MenuItemGroupBuildable;
import org.int4.fx.values.model.WritableModel;

/**
 * Builder for a model-backed radio group within a menu.
 * <p>
 * The options of the group are taken from the {@link org.int4.fx.values.domain.IndexedView}
 * of the model's domain. The group contributes a contiguous block of
 * {@link javafx.scene.control.RadioMenuItem}s (and a disabled item when the
 * domain exceeds the configured limit), preceded by a separator unless the
 * group is the first item of the menu.
 * <p>
 * An inapplicable model hides the entire group. The group contributes only an
 * invisible separator anchor when the menu is built; its options are created
 * the first time the menu is shown and rebuilt when the domain changed. Value
 * changes update the selected radio item; domain changes observed while the
 * menu is open are applied the next time the menu is hidden.
 * <p>
 * Example:
 * <pre>{@code
 * Menu menu = FX.menu().text("View").items(
 *   FX.menuItem().text("Actual Size").onAction(e -> actualSize()),
 *   FX.radioButtons().model(zoomModel).label(Zoom::displayName).limit(10)
 * ).build();
 * }</pre>
 * <p>
 * The {@code limit} bounds the number of values shown, keeping a radio group
 * usable when the domain is large. The default is {@value #DEFAULT_LIMIT};
 * values beyond the limit are represented by a disabled overflow item. If the
 * selected value lies beyond the limit, it replaces the last visible option so
 * that the current selection remains visible.
 * <p>
 * Null values and duplicate values are the responsibility of the domain and
 * the label function: a {@code null} value is allowed and is passed to the
 * label function, and duplicate values will result in multiple radio items
 * representing the same selection.
 * <p>
 * Style classes supplied to the builder are added to each generated radio item.
 * A builder without a model contributes no items.
 */
public final class RadioButtonsBuilder implements MenuItemGroupBuildable {

  /**
   * The default maximum number of options in a radio group.
   */
  public static final int DEFAULT_LIMIT = 20;

  private final List<String> styleClasses;

  private int limit = DEFAULT_LIMIT;

  /**
   * Creates a new builder using the default limit.
   * <p>
   * By default no style classes are added.
   *
   * @param styleClasses style classes added to each radio item, cannot be {@code null} but can be empty
   * @throws NullPointerException if {@code styleClasses} or any element is {@code null}
   */
  public RadioButtonsBuilder(String... styleClasses) {
    this.styleClasses = List.of(styleClasses);
  }

  /**
   * Sets the maximum number of options shown in the radio group.
   *
   * @param limit the maximum number of options, must be positive
   * @return the fluent builder, never {@code null}
   * @throws IllegalArgumentException if {@code limit} is not positive
   */
  public RadioButtonsBuilder limit(int limit) {
    this.limit = validateLimit(limit);

    return this;
  }

  /**
   * Links the radio group to a model.
   * <p>
   * The model's domain must provide an
   * {@link org.int4.fx.values.domain.IndexedView}; if no such view is
   * available, the group contributes no items. In most cases a
   * {@link org.int4.fx.values.model.ChoiceModel} is used, but any
   * {@link WritableModel} with an indexed domain is supported. By default no
   * model is linked and the group contributes no items.
   *
   * @param <T> the value type of the model
   * @param model the model to link, cannot be {@code null}
   * @return a builder for the typed radio group, never {@code null}
   * @throws NullPointerException if {@code model} is {@code null}
   * @see org.int4.fx.values.model.ChoiceModel
   */
  public <T> Typed<T> model(WritableModel<T> model) {
    return new Typed<>(model, limit, styleClasses);
  }

  @Override
  public MenuItemGroup buildGroup() {
    return EmptyMenuItemGroup.INSTANCE;
  }

  /**
   * A radio group builder with a known value type.
   * <p>
   * This builder is created by {@link #model(WritableModel)} and adds the
   * label and limit options that depend on the value type.
   *
   * @param <T> the value type of the model
   */
  public static final class Typed<T> implements MenuItemGroupBuildable {
    private final WritableModel<T> model;
    private final List<String> styleClasses;

    private Function<? super T, String> label = String::valueOf;
    private int limit;

    Typed(WritableModel<T> model, int limit, List<String> styleClasses) {
      this.model = Objects.requireNonNull(model, "model");
      this.limit = limit;
      this.styleClasses = styleClasses;
    }

    /**
     * Sets the maximum number of options shown in the radio group.
     *
     * @param limit the maximum number of options, must be positive
     * @return the fluent builder, never {@code null}
     * @throws IllegalArgumentException if {@code limit} is not positive
     */
    public Typed<T> limit(int limit) {
      this.limit = validateLimit(limit);

      return this;
    }

    /**
     * Sets the function that provides the text for a domain value.
     * <p>
     * The default is {@link String#valueOf(Object)}, which also handles
     * {@code null} values. The function is called when the options are
     * (re)built, not on every selection change.
     *
     * @param label the label function, cannot be {@code null}
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code label} is {@code null}
     */
    public Typed<T> label(Function<? super T, String> label) {
      this.label = Objects.requireNonNull(label, "label");

      return this;
    }

    @Override
    public MenuItemGroup buildGroup() {
      return new RadioButtonGroup<>(model, label, limit, styleClasses);
    }
  }

  private static int validateLimit(int limit) {
    if(limit < 1) {
      throw new IllegalArgumentException("limit must be positive: " + limit);
    }

    return limit;
  }
}
