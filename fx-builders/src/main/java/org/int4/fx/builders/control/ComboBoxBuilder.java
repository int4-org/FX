package org.int4.fx.builders.control;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import javafx.beans.property.Property;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ListCell;

import org.int4.fx.builders.internal.ModelLinker;
import org.int4.fx.core.util.RawValue;
import org.int4.fx.values.internal.DomainListBridge;
import org.int4.fx.values.model.WritableModel;

/**
 * Abstract base builder for {@link ComboBox} instances.
 * <p>
 * This contains any untyped methods.
 *
 * @param <C> the concrete {@link ComboBox} type
 * @param <B> the concrete builder type
 */
public abstract class ComboBoxBuilder<C extends ComboBox<?>, B extends ComboBoxBuilder<C, B>> extends AbstractComboBoxBaseBuilder<C, B> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param instantiator the control instantiator, cannot be {@code null}
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public ComboBoxBuilder(Supplier<C> instantiator, String... styleClasses) {
    super(instantiator, styleClasses);
  }

  /**
   * Sets the number of visible rows in the combo box popup.
   * <p>
   * The default is {@code 10}.
   *
   * @param count the number of rows to show
   * @return the fluent builder, never {@code null}
   * @see ComboBox#setVisibleRowCount(int)
   */
  public B visibleRowCount(int count) {
    return apply(c -> c.setVisibleRowCount(count));
  }

  /*
   * Here are all the typed methods, but unexposed. The Raw builder exposes these
   * as type-determining methods, while the Typed builder exposes them as fixed
   * type methods.
   */

  static <T> Typed<T> cellFactory(Typed<T> builder, Supplier<ListCell<T>> cellFactory) {
    Objects.requireNonNull(cellFactory, "cellFactory");

    return builder.apply(c -> c.setCellFactory(lv -> cellFactory.get()));
  }

  static <T> Typed<T> buttonCell(Typed<T> builder, ListCell<T> cell) {
    Objects.requireNonNull(cell, "cell");

    return builder.apply(c -> c.setButtonCell(cell));
  }

  static <T> Typed<T> value(Typed<T> builder, Property<T> property) {
    Objects.requireNonNull(property, "property");

    return builder.apply(c -> c.valueProperty().bindBidirectional(property));
  }

  static <T> Typed<T> items(Typed<T> builder, List<T> items) {
    Objects.requireNonNull(items, "items");

    return builder.apply(c -> {
      ObservableList<T> list = FXCollections.observableArrayList(items);

      c.setItems(builder.comparator == null ? list : new SortedList<>(list, builder.comparator));
    });
  }

  static <T> Typed<T> items(Typed<T> builder, ObservableList<T> items) {
    Objects.requireNonNull(items, "items");

    return builder.apply(c -> c.setItems(builder.comparator == null ? items : new SortedList<>(items, builder.comparator)));
  }

  @SuppressWarnings("unchecked")
  final <T> Typed<T> toTyped() {
    Typed<T> builder = new Typed<>();

    return builder.apply(c -> this.initialize((C)c));  // effectively "copies" all previous options
  }

  /**
   * Raw builder variant for {@link ComboBox} instances.
   * <p>
   * This contains typed methods that result in a {@link Typed} variant of the builder.
   */
  public static final class Raw extends ComboBoxBuilder<ComboBox<?>, Raw> {

    /**
     * Creates a new builder with optional style classes.
     *
     * @param styleClasses the style classes, cannot be {@code null} but can be empty
     * @throws NullPointerException if any argument is {@code null}
     */
    public Raw(String... styleClasses) {
      super(ComboBox::new, styleClasses);
    }

    /**
     * Binds the selected value bidirectionally to a property.
     * <p>
     * This method establishes the concrete type of the builder.
     *
     * @param <T> the type of the items and the new type of the builder
     * @param property the property to bind to, cannot be {@code null}
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code property} is {@code null}
     * @see ComboBoxBase#valueProperty()
     */
    public final <T> Typed<T> value(Property<T> property) {
      return value(toTyped(), property);
    }

    /**
     * Sets the items from a fixed list.
     * <p>
     * This method establishes the concrete type of the builder.
     *
     * @param <T> the type of the items and the new type of the builder
     * @param items the items to set, cannot be {@code null} but can be empty
     * @return the fluent builder, typed to {@code T}, never {@code null}
     * @throws NullPointerException if {@code items} is {@code null}
     */
    public final <T> Typed<T> items(List<T> items) {
      return items(toTyped(), items);
    }

    /**
     * Sets the items from an observable list.
     * <p>
     * This method establishes the concrete type of the builder.
     *
     * @param <T> the type of the items and the new type of the builder
     * @param items the observable items list, cannot be {@code null} but can be empty
     * @return the fluent builder, typed to {@code T}, never {@code null}
     * @throws NullPointerException if {@code items} is {@code null}
     */
    public final <T> Typed<T> items(ObservableList<T> items) {
      return items(toTyped(), items);
    }

    /**
     * Populates the items from the model's domain and keeps the control's selection
     * synchronized with the model value.
     * <p>
     * The model is expected to expose an {@link org.int4.fx.values.domain.IndexedView} via its domain; if no
     * such view is present, the control's items list will be empty.
     * <p>
     * In most cases this method is used with a {@link org.int4.fx.values.model.ChoiceModel}, but any
     * {@link WritableModel} providing an {@link org.int4.fx.values.domain.IndexedView} is supported.
     * <p>
     * This method establishes the concrete type of the builder.
     *
     * @param <T> the type of the items and the new type of the builder
     * @param model the value model backing this control; cannot be {@code null}
     * @return the fluent builder, typed to {@code T}, never {@code null}
     * @throws NullPointerException if {@code model} is {@code null}
     * @see org.int4.fx.values.model.ChoiceModel
     * @see WritableModel
     * @see org.int4.fx.values.domain.IndexedView
     */
    public final <T> Typed<T> model(WritableModel<T> model) {
      return model(toTyped(), model);
    }

    /**
     * Sets a comparator used to sort items.
     * <p>
     * When specified, item lists are wrapped in a {@link javafx.collections.transformation.SortedList}.
     * <p>
     * This method establishes the concrete type of the builder.
     *
     * @param <T> the type of the items and the new type of the builder
     * @param comparator the comparator to use
     * @return the fluent builder, never {@code null}
     * @see javafx.collections.transformation.SortedList
     */
    public final <T> Typed<T> comparator(Comparator<T> comparator) {
      Typed<T> builder = toTyped();

      builder.comparator = comparator;

      return builder;
    }
  }

  /**
   * Typed builder variant for {@link ComboBox} instances.
   * <p>
   * This contains methods available after the type has been established.
   *
   * @param <T> the type of the combo box
   */
  public static final class Typed<T> extends ComboBoxBuilder<ComboBox<T>, Typed<T>> {
    private Comparator<T> comparator;

    Typed() {
      super(ComboBox::new);
    }

    /**
     * Binds the selected value bidirectionally to a property.
     * <p>
     * By default the value property is not bound.
     *
     * @param property the property to bind to, cannot be {@code null}
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code property} is {@code null}
     * @see ComboBoxBase#valueProperty()
     */
    public Typed<T> value(Property<T> property) {
      return value(this, property);
    }

    /**
     * Sets the items from a fixed list.
     * <p>
     * By default the combo box has no items.
     *
     * @param items the items to set, cannot be {@code null} but can be empty
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code items} is {@code null}
     */
    public Typed<T> items(List<T> items) {
      return items(this, items);
    }

    /**
     * Sets the items from an observable list.
     * <p>
     * The list is used directly, so changes to it are reflected in the control.
     *
     * @param items the observable items list, cannot be {@code null} but can be empty
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code items} is {@code null}
     */
    public Typed<T> items(ObservableList<T> items) {
      return items(this, items);
    }

    /**
     * Populates the items from the model's domain and keeps the control's selection
     * synchronized with the model value.
     * <p>
     * The model is expected to expose an {@link org.int4.fx.values.domain.IndexedView} via its domain; if no
     * such view is present, the control's items list will be empty.
     * <p>
     * In most cases this method is used with a
     * {@link org.int4.fx.values.model.ChoiceModel}, but any
     * {@link WritableModel} providing an {@link org.int4.fx.values.domain.IndexedView} is supported.
     * <p>
     * By default no model is linked.
     *
     * @param model the value model backing this control; cannot be {@code null}
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code model} is {@code null}
     * @see org.int4.fx.values.model.ChoiceModel
     * @see WritableModel
     * @see org.int4.fx.values.domain.IndexedView
     */
    public Typed<T> model(WritableModel<T> model) {
      return model(this, model);
    }

    /**
     * Sets the cell factory used to create cells for the combo box popup.
     * <p>
     * By default the JavaFX default cell factory is used.
     *
     * @param cellFactory a supplier creating new {@link ListCell} instances, cannot be {@code null}
     * @return the fluent builder, never {@code null}
     * @throws NullPointerException if {@code cellFactory} is {@code null}
     * @see ComboBox#setCellFactory(javafx.util.Callback)
     */
    public Typed<T> cellFactory(Supplier<ListCell<T>> cellFactory) {
      return cellFactory(this, cellFactory);
    }

    /**
     * Sets the button cell used to render the selected item.
     * <p>
     * The default is {@code null}, which lets the combo box use the cell
     * factory.
     *
     * @param cell the button cell
     * @return the fluent builder, never {@code null}
     * @see ComboBox#setButtonCell(ListCell)
     */
    public Typed<T> buttonCell(ListCell<T> cell) {
      return buttonCell(this, cell);
    }

    /**
     * Sets a comparator used to sort items.
     * <p>
     * When specified, item lists are wrapped in a {@link javafx.collections.transformation.SortedList}.
     * By default items are not sorted.
     *
     * @param comparator the comparator to use
     * @return the fluent builder, never {@code null}
     * @see javafx.collections.transformation.SortedList
     */
    public Typed<T> comparator(Comparator<T> comparator) {
      this.comparator = comparator;

      return this;
    }
  }

  static <T> Typed<T> model(Typed<T> builder, WritableModel<T> model) {
    Objects.requireNonNull(model, "model");

    return builder.apply(node -> {
      DomainListBridge<T> items = DomainListBridge.of(model.getDomain());

      node.setItems(builder.comparator == null ? items : new SortedList<>(items, builder.comparator));

      ModelLinker<ComboBox<T>, T> linker = ModelLinker.sync(
        node,
        model,
        rv -> node.setValue(switch(rv) {
          case RawValue.Converted<T> c -> c.value();
          case RawValue.Incompatible(_) -> null;
        })
      );

      node.valueProperty().subscribe((ov, nv) -> linker.push(nv));

      linker.onTransition(t -> {

        /*
         * Item changes can clear the selection when the selected value is no longer
         * present. Clearing it explicitly first keeps the selected index predictable,
         * and restoring the value afterwards keeps an out-of-domain input visible when
         * the control is dirty; the model value is applied afterwards when it is not.
         */

        T value = node.getValue();

        node.getSelectionModel().clearSelection();
        node.setValue(null);

        items.apply(t);

        // Restore correct state:
        node.setValue(model.isApplicable() ? value : null);
      });
    });
  }
}