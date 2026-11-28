package org.int4.fx.values.model;

import java.util.function.Consumer;

import javafx.beans.value.ObservableValue;

import org.int4.fx.core.util.RawValue;
import org.int4.fx.core.util.Template;
import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.DomainSource;

/**
 * A {@code WritableModel} extends {@link ObservableModel} with support for
 * validation and value mutation, while exposing a read-only view of its
 * associated {@link Domain}.
 * <p>
 * A writable model is also a {@link DomainSource}: {@link #domain()} exposes
 * the current domain as state, and {@link DomainSource#transitions(Consumer)}
 * reports domain changes.
 * <p>
 * Use {@link Model} when the model must also be able to replace the domain
 * source it follows.
 * <p>
 * <strong>Value semantics:</strong>
 * <ul>
 *   <li>{@link #getValue()} returns {@code null} if the model is not
 *       applicable, currently invalid, or if the stored value is
 *       actually {@code null}.</li>
 *   <li>Setting a value via {@link #setValue(Object)} updates the stored
 *       value and triggers listener notifications; {@link #setIncompatible(Template)}
 *       records an input conversion failure instead.</li>
 * </ul>
 *
 * @param <T> the internal value type stored by this model
 */
public interface WritableModel<T> extends ObservableModel<T>, DomainSource<T> {

  /**
   * The current domain of this model.
   * <p>
   * The domain is published atomically with the model's value, validity and
   * applicability, so observers always see a consistent snapshot. Changes to
   * the domain may affect the validity of the current value; use
   * {@link #transitions(Consumer)} to observe the changes themselves.
   *
   * @return an observable value containing the current domain, never {@code null}
   */
  ObservableValue<Domain<T>> domain();

  /**
   * Returns {@code true} if this model is currently invalid.
   *
   * @return {@code true} if the model is invalid
   */
  default boolean isInvalid() {
    return !isValid();
  }

  /**
   * An observable indicating whether this model is currently invalid.
   * <p>
   * This observable is the logical negation of {@link #valid()}.
   *
   * @return an observable value indicating whether the model is currently invalid, never {@code null}
   */
  default ObservableValue<Boolean> invalid() {
    return valid().map(v -> !v);
  }

  /**
   * Returns {@code true} if this model is currently valid.
   * <p>
   * A model is typically considered valid if it is not applicable, or if
   * its current value satisfies the associated domain and conversion
   * constraints.
   *
   * @return {@code true} if the model is valid
   */
  default boolean isValid() {
    return valid().getValue();
  }

  /**
   * An observable indicating whether this model is currently valid.
   * <p>
   * Validity reflects whether the model's current value satisfies the
   * associated domain and conversion constraints.
   *
   * @return an observable value indicating whether the model is currently valid, never {@code null}
   */
  ObservableValue<Boolean> valid();

  /**
   * Returns the current value of the model if it is both applicable and valid.
   * <p>
   * This method returns {@code null} if:
   * <ul>
   *   <li>The model is not {@link #isApplicable()}</li>
   *   <li>The model is {@link #isInvalid()}</li>
   *   <li>The stored value is actually {@code null}</li>
   * </ul>
   * Use {@link #getRawValue()} to access the underlying stored value
   * unconditionally.
   *
   * @return the current value of the model, or {@code null} if the model
   *   is not applicable or currently invalid
   */
  @Override
  T getValue();

  /**
   * Marks this model's current input as incompatible.
   * <p>
   * This is used when a control cannot convert its current input to the model's
   * value type. The model becomes invalid, {@link #getValue()} returns
   * {@code null}, and {@link #getRawValue()} becomes
   * {@link RawValue.Incompatible}.
   * <p>
   * A subsequent successful {@link #setValue(Object)} or model-specific edit
   * clears the incompatible state.
   *
   * @param reason the reason the input is incompatible, cannot be {@code null}
   * @throws NullPointerException if {@code reason} is {@code null}
   */
  void setIncompatible(Template reason);

  /**
   * Sets the stored value of this model.
   * <p>
   * The supplied value becomes the model's current value and its validity
   * is recomputed against the current domain.
   *
   * @param newValue the new value to store
   */
  void setValue(T newValue);
}
