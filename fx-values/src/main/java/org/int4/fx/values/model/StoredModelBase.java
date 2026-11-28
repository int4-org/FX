package org.int4.fx.values.model;

import org.int4.fx.values.domain.DomainSource;

/**
 * Base class for models that store their value directly in the model's raw
 * value.
 *
 * @param <T> the value type
 */
abstract class StoredModelBase<T> extends WritableModelBase<T> {

  StoredModelBase(T initialValue, DomainSource<T> source) {
    super(initialValue, source);
  }

  @Override
  protected final void writeValue(T newValue) {
    publishRawValue(evaluate(newValue));
  }
}
