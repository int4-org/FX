package org.int4.fx.values.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.value.ObservableValue;
import javafx.util.Subscription;

import org.int4.fx.core.util.RawValue;
import org.int4.fx.core.util.Template;
import org.int4.fx.core.util.UpdatableValue;
import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.DomainSource;
import org.int4.fx.values.domain.Edit;
import org.int4.fx.values.domain.Membership;

abstract class WritableModelBase<T> extends ObservableModelBase<T> implements WritableModel<T> {
  private final UpdatableValue<Domain<T>> domain = UpdatableValue.of();
  private final UpdatableValue<Boolean> valid = UpdatableValue.of();
  private final UpdatableValue<Boolean> applicable;
  private final UpdatableValue<RawValue<T>> rawValue;

  private final List<Consumer<DomainTransition<T>>> transitionSubscribers = new ArrayList<>();

  private DomainSource<T> source;
  private Subscription sourceSubscription = Subscription.EMPTY;

  WritableModelBase(T initialValue, DomainSource<T> source) {
    Objects.requireNonNull(source, "source");

    this.source = source;

    UpdatableValue<Boolean> applicable = UpdatableValue.of();
    UpdatableValue<RawValue<T>> rawValue = UpdatableValue.of();

    super(applicable.asObservableValue(), rawValue.asObservableValue());

    this.applicable = applicable;
    this.rawValue = rawValue;

    Domain<T> initialDomain = source.getDomain();
    RawValue<T> newRawValue = evaluateValue(initialDomain, initialValue);

    UpdatableValue.set(
      domain, initialDomain,
      applicable, !initialDomain.equals(Domain.inapplicable()),
      valid, determineValidity(initialDomain, newRawValue),
      rawValue, newRawValue
    );

    sourceSubscription = source.transitions(this::onTransition);
  }

  @Override
  public final ObservableValue<Boolean> valid() {
    return valid.asObservableValue();
  }

  @Override
  public final ObservableValue<Domain<T>> domain() {
    return domain.asObservableValue();
  }

  @Override
  public final Domain<T> getDomain() {
    return domain.getValue();
  }

  @Override
  public final Subscription transitions(Consumer<DomainTransition<T>> consumer) {
    Objects.requireNonNull(consumer, "consumer");

    transitionSubscribers.add(consumer);

    return () -> transitionSubscribers.remove(consumer);
  }

  final void bindSource(DomainSource<T> source) {
    Objects.requireNonNull(source, "source");

    if(source == this.source) {
      return;
    }

    sourceSubscription.unsubscribe();

    this.source = source;
    this.sourceSubscription = source.transitions(this::onTransition);

    updateDomain(source.getDomain());
  }

  @Override
  public final void setValue(T newValue) {
    writeValue(newValue);
  }

  /**
   * Writes a new value to this model.
   * <p>
   * Called by {@link #setValue(Object)} and
   * {@link #trySet(Object, Function, Template)} after any conversion has
   * succeeded.
   * <p>
   * Implementations must apply or store the value and publish the resulting
   * raw value through {@link #publishRawValue(RawValue)}. There is no
   * superclass implementation to call.
   *
   * @param newValue the new value to write
   */
  protected abstract void writeValue(T newValue);

  /**
   * Publishes a new raw value for this model.
   * <p>
   * Subclasses that derive their value from another source, such as an editor,
   * can use this method to update the model while keeping its validity and
   * notifications consistent.
   *
   * @param rawValue the new raw value, cannot be {@code null}
   * @throws NullPointerException if {@code rawValue} is {@code null}
   */
  protected final void publishRawValue(RawValue<T> rawValue) {
    publish(Objects.requireNonNull(rawValue, "rawValue"));
  }

  /**
   * Evaluates the given value against this model's current domain.
   * <p>
   * The value is made immutable through {@link #makeImmutable(Object)} before
   * it is evaluated.
   *
   * @param value the value to evaluate, can be {@code null}
   * @return the evaluated raw value, never {@code null}
   */
  protected final RawValue<T> evaluate(T value) {
    return evaluateValue(getDomain(), value);
  }

  @Override
  public <U> boolean trySet(U value, Function<U, T> converter, Template template) {
    Objects.requireNonNull(template, "template");

    RawValue<T> convertedValue = convert(value, converter, template);
    RawValue<T> current = getRawValue();

    if(!Objects.equals(current, convertedValue)) {
      if(convertedValue instanceof RawValue.Converted<T> converted) {
        writeValue(converted.value());
      }
      else {
        publish(convertedValue);
      }

      return !(convertedValue instanceof RawValue.Incompatible);
    }

    return false;
  }

  final void updateDomain(Domain<T> domain) {
    Objects.requireNonNull(domain, "domain");

    Domain<T> previous = this.domain.getValue();

    if(domain == previous) {
      return;  // no change
    }

    RawValue<T> newRawValue = reevaluate(domain);

    UpdatableValue.batch(() -> {
      UpdatableValue.set(
        this.domain, domain,
        applicable, !domain.equals(Domain.inapplicable()),
        valid, determineValidity(domain, newRawValue),
        rawValue, newRawValue
      );

      publishTransition(new DomainTransition<>(previous, domain, new Edit.Replaced<>()));
    });
  }

  private void onTransition(DomainTransition<T> transition) {
    Domain<T> previous = domain.getValue();
    Domain<T> successor = transition.successor();

    if(successor == previous) {
      return;
    }

    RawValue<T> newRawValue = reevaluate(successor);

    UpdatableValue.batch(() -> {
      UpdatableValue.set(
        domain, successor,
        applicable, !successor.equals(Domain.inapplicable()),
        valid, determineValidity(successor, newRawValue),
        rawValue, newRawValue
      );

      publishTransition(new DomainTransition<>(previous, successor, transition.edit()));
    });
  }

  private void publishTransition(DomainTransition<T> transition) {
    if(!transitionSubscribers.isEmpty()) {
      for(Consumer<DomainTransition<T>> subscriber : List.copyOf(transitionSubscribers)) {
        try {
          subscriber.accept(transition);
        }
        catch(Throwable t) {
          reportSubscriberFailure(t);
        }
      }
    }
  }

  private static void reportSubscriberFailure(Throwable failure) {
    Thread thread = Thread.currentThread();

    thread.getUncaughtExceptionHandler().uncaughtException(thread, failure);
  }

  private void publish(RawValue<T> newRawValue) {
    UpdatableValue.set(
      valid, determineValidity(getDomain(), newRawValue),
      rawValue, newRawValue
    );
  }

  private RawValue<T> reevaluate(Domain<T> domain) {
    return switch(getRawValue()) {
      case RawValue.Incompatible<T> i -> i;
      case RawValue<T> rv -> evaluateValue(domain, rv.orElseThrow());
    };
  }

  private <U> RawValue<T> convert(U value, Function<U, T> converter, Template template) {
    try {
      return evaluateValue(getDomain(), converter.apply(value));
    }
    catch(Exception e) {
      return RawValue.incompatible(template);
    }
  }

  private RawValue<T> evaluateValue(Domain<T> domain, T newValue) {
    T immutableNewValue = newValue == null ? null : makeImmutable(newValue);

    return switch(domain.evaluate(immutableNewValue)) {
      case Membership.Member() -> RawValue.valid(immutableNewValue);
      case Membership.Excluded(Template reason) -> RawValue.invalid(immutableNewValue, reason);
    };
  }

  private boolean determineValidity(Domain<T> domain, RawValue<T> newRawValue) {
    return domain.equals(Domain.inapplicable()) || newRawValue instanceof RawValue.Valid;
  }

  /**
   * Override this method if a call to {@link WritableModel#setValue(Object)} requires another
   * action to make the value immutable.
   *
   * @param input the input value, not {@code null}
   * @return the adjusted value, not {@code null}
   */
  protected T makeImmutable(T input) {
    return input;
  }
}
