package org.int4.fx.values.model;

import java.util.List;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.ListEditor;

/**
 * A composite model that allows multiple choices to be selected from a domain.
 * <p>
 * This model manages an ordered collection of selected items of type {@code T}.
 * The items are held by the model's {@link #editor() editor}, and are edited
 * through that editor. The editor is also the source of the individual items:
 * its domain is a list-backed domain whose indexed view exposes the current
 * items. This makes the editor suitable for mirroring in a view with
 * {@link org.int4.fx.values.observable.DomainLists#observable(org.int4.fx.values.domain.DomainSource)}.
 * <p>
 * It characterises the validity of the selection through the tiered validation
 * strategy of {@link CompositeModel}:
 * <ul>
 *   <li><b>Composite Domain</b>: Validates the collective selection (e.g.,
 *       checking if the number of selected items is within a specific range).</li>
 *   <li><b>Element Domain</b>: Validates the individual elements (e.g.,
 *       checking if each selected item is a member of an expected set).</li>
 * </ul>
 * <p>
 * The effective domain of the model is automatically recomputed whenever the
 * composite or element domains are modified. If either the composite or element
 * domain is {@link Domain#inapplicable()}, the model's effective domain also
 * becomes inapplicable.
 * <p>
 * <b>Behavioral Notes:</b>
 * <ul>
 *   <li><b>Permissiveness</b>: This model is permissive. Edits will always update
 *       the selection, even if the resulting selection violates the constraints
 *       of the composite or element domains. In such cases, the model simply
 *       becomes {@link #valid() invalid}. Note that {@link #getValue()} returns
 *       {@code null} when the model is invalid or inapplicable.</li>
 *   <li><b>Duplicates</b>: Duplicate items can be added to the selection. This model
 *       does not enforce uniqueness. Whether a selection containing duplicates is
 *       valid depends on the composite domain.</li>
 *   <li><b>Order</b>: The order of elements is preserved as they are added.</li>
 *   <li><b>Storage</b>: The items are stored by the editor. A failed conversion
 *       marks the model as incompatible but leaves the editor's items intact;
 *       the next edit continues from those items and re-evaluates the model.</li>
 *   <li><b>Null Items</b>: {@code null} items can be added. The resulting
 *       validity is determined by the element domain.</li>
 * </ul>
 * <p>
 * The model's value is the current list of items, or {@code null} when the
 * stored value is {@code null} or the list is invalid. Setting a {@code null}
 * value clears the editor.
 *
 * @param <T> the type of the elements in the selection
 */
public interface MultiChoiceModel<T> extends CompositeModel<List<T>, T> {

  /**
   * Creates a new {@code MultiChoiceModel} with an unrestricted selection and
   * a non-null element domain.
   *
   * @param <T> the type of the elements
   * @return a new multi-choice model, never {@code null}
   */
  public static <T> MultiChoiceModel<T> of() {
    return of(Domain.nonNull());
  }

  /**
   * Creates a new {@code MultiChoiceModel} with an unrestricted selection and
   * the specified element domain.
   *
   * @param <T> the type of the elements
   * @param elementDomain the domain used to validate individual elements, cannot be {@code null}
   * @return a new multi-choice model, never {@code null}
   * @throws NullPointerException if {@code elementDomain} is {@code null}
   */
  public static <T> MultiChoiceModel<T> of(Domain<T> elementDomain) {
    return of(List.of(), elementDomain);
  }

  /**
   * Creates a new {@code MultiChoiceModel} with the specified initial selection
   * and element domain.
   *
   * @param <T> the type of the elements
   * @param initialValue the initial list of selected items, cannot be {@code null}
   * @param elementDomain the domain used to validate individual elements, cannot be {@code null}
   * @return a new multi-choice model, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   */
  public static <T> MultiChoiceModel<T> of(List<T> initialValue, Domain<T> elementDomain) {
    return of(initialValue, Domain.nonNull(), elementDomain);
  }

  /**
   * Creates a new {@code MultiChoiceModel} with the specified initial selection,
   * composite domain, and element domain.
   *
   * @param <T> the type of the elements
   * @param initialValue the initial list of selected items, cannot be {@code null}
   * @param compositeDomain the domain used to validate the composite selection, cannot be {@code null}
   * @param elementDomain the domain used to validate individual elements, cannot be {@code null}
   * @return a new multi-choice model, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   */
  public static <T> MultiChoiceModel<T> of(List<T> initialValue, Domain<List<T>> compositeDomain, Domain<T> elementDomain) {
    return new SimpleMultiChoiceModel<>(initialValue, compositeDomain, elementDomain);
  }

  /**
   * Returns the editor for the items of this model.
   * <p>
   * The returned editor is the source of the current items. Its domain is a
   * list-backed domain, so its indexed view exposes the current items. Edits
   * made through the editor immediately update this model's value and
   * validity.
   * <p>
   * The same editor instance is returned on every call.
   *
   * @return the item editor, never {@code null}
   */
  ListEditor<T> editor();
}
