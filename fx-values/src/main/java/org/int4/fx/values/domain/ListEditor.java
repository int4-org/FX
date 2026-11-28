package org.int4.fx.values.domain;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import javafx.util.Subscription;

/**
 * An {@link Editor} for a list-backed domain.
 * <p>
 * A list editor edits the items of a list-backed domain. Each edit advances the
 * domain and is published as a {@link org.int4.fx.values.domain.DomainSource.DomainTransition},
 * which makes the editor a {@link DomainSource}: the current domain is available
 * through {@link #getDomain()} and changes can be observed through
 * {@link #transitions(Consumer)}.
 * <p>
 * Multiple edits can be grouped with {@link #batch(Runnable)}, so subscribers
 * see their combined effect as a single transition.
 *
 * @param <T> the element type
 */
public interface ListEditor<T> extends Editor<T>, DomainSource<T> {

  /**
   * Inserts an element at the start of the list.
   *
   * @param element the element to insert, can be {@code null} if the domain allows null
   */
  default void addFirst(T element) {
    add(0, element);
  }

  /**
   * Appends an element to the end of the list.
   *
   * @param element the element to append, can be {@code null} if the domain allows null
   */
  default void addLast(T element) {
    add(element);
  }

  /**
   * Removes and returns the first element.
   *
   * @return the removed element, can be {@code null}
   * @throws IndexOutOfBoundsException if the list is empty
   */
  default T removeFirst() {
    return remove(0);
  }

  /**
   * Removes and returns the last element.
   *
   * @return the removed element, can be {@code null}
   * @throws IndexOutOfBoundsException if the list is empty
   */
  default T removeLast() {
    return remove(size() - 1);
  }

  /**
   * Appends an element to the end of the list.
   *
   * @param element the element to append, can be {@code null} if the domain allows null
   */
  default void add(T element) {
    add(size(), element);
  }

  /**
   * Appends all elements to the end of the list.
   * <p>
   * The default implementation inserts the elements one by one. Implementations
   * may override this to publish a single transition.
   * <p>
   * The behavior of this operation is undefined if the specified collection is
   * modified while the operation is in progress. This will occur if the
   * collection is backed by this editor and is not empty.
   *
   * @param elements the elements to append, cannot be {@code null} but can be empty
   * @return {@code true} if the list changed as a result of the call
   * @throws NullPointerException if {@code elements} is {@code null}
   */
  default boolean addAll(Collection<? extends T> elements) {
    return addAll(size(), elements);
  }

  /**
   * Inserts all elements at the given index.
   * <p>
   * The default implementation inserts the elements one by one. Implementations
   * may override this to publish a single transition.
   * <p>
   * The behavior of this operation is undefined if the specified collection is
   * modified while the operation is in progress. This will occur if the
   * collection is backed by this editor and is not empty.
   *
   * @param index the insertion index, from {@code 0} to {@link #size()} inclusive
   * @param elements the elements to insert, cannot be {@code null} but can be empty
   * @return {@code true} if the list changed as a result of the call
   * @throws NullPointerException if {@code elements} is {@code null}
   * @throws IndexOutOfBoundsException if {@code index} is negative or greater than {@link #size()}
   */
  default boolean addAll(long index, Collection<? extends T> elements) {
    Objects.requireNonNull(elements, "elements");

    if(index < 0 || index > size()) {
      throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size());
    }
    if(elements.isEmpty()) {
      return false;
    }

    long next = index;

    for(T element : elements) {
      add(next++, element);
    }

    return true;
  }

  /**
   * Runs multiple edits as one transaction.
   * <p>
   * The outermost batch publishes a single transition after the action
   * completes. A nested batch creates a savepoint: if its action throws, only
   * the changes made within that batch are discarded; changes made earlier in
   * the enclosing batch remain.
   *
   * @param action the action containing the edits, cannot be {@code null}
   * @throws NullPointerException if {@code action} is {@code null}
   * @throws UnsupportedOperationException if batching is not supported
   */
  default void batch(Runnable action) {
    throw new UnsupportedOperationException("batch not supported");
  }

  /**
   * Subscribes to transitions produced by edits.
   * <p>
   * The subscriber is not called for the editor's current state; it only receives
   * transitions caused by later edits.
   * <p>
   * If a subscriber throws, the exception is reported to the current thread's
   * uncaught exception handler. Remaining subscribers are still notified.
   *
   * @param consumer a consumer for transitions, cannot be {@code null}
   * @return a subscription that can be used to cancel the subscription, never {@code null}
   * @throws NullPointerException if {@code consumer} is {@code null}
   */
  @Override
  default Subscription transitions(Consumer<DomainTransition<T>> consumer) {
    throw new UnsupportedOperationException("transitions not supported");
  }

  /**
   * Returns the number of elements in the list.
   *
   * @return the number of elements
   */
  long size();

  /**
   * Removes all elements from the list.
   */
  void clear();

  /**
   * Replaces all elements in the list.
   * <p>
   * The default implementation replaces the common prefix in place and then
   * removes or appends the remaining elements. Implementations may override
   * this to publish a single transition.
   * <p>
   * The behavior of this operation is undefined if the specified collection is
   * modified while the operation is in progress. This will occur if the
   * collection is backed by this editor and is not empty.
   *
   * @param elements the replacement elements, cannot be {@code null} but can be empty
   * @return {@code true} if the list changed as a result of the call
   * @throws NullPointerException if {@code elements} is {@code null}
   */
  default boolean setAll(Collection<? extends T> elements) {
    Objects.requireNonNull(elements, "elements");

    long currentSize = size();
    long incomingSize = elements.size();
    long common = Math.min(currentSize, incomingSize);
    boolean changed = currentSize != incomingSize;
    Iterator<? extends T> source = elements.iterator();

    for(long index = 0; index < common; index++) {
      T element = source.next();
      T previous = set(index, element);

      if(!Objects.equals(previous, element)) {
        changed = true;
      }
    }

    if(currentSize > common) {
      for(long index = currentSize; index-- > common;) {
        remove(index);
      }
    }
    else {
      while(source.hasNext()) {
        add(source.next());
      }
    }

    return changed;
  }

  /**
   * Replaces the elements in the given range with the supplied elements.
   * <p>
   * The range is half-open: {@code from} is inclusive and {@code to} is
   * exclusive. The default implementation removes the range one element at a
   * time and then inserts the supplied elements one by one. Implementations may
   * override this to publish a single transition.
   * <p>
   * The behavior of this operation is undefined if the specified collection is
   * modified while the operation is in progress. This will occur if the
   * collection is backed by this editor and is not empty.
   *
   * @param from the start index, inclusive, from {@code 0} to {@code size}
   * @param to the end index, exclusive, from {@code from} to {@code size}
   * @param elements the replacement elements, cannot be {@code null} but can be empty
   * @return {@code true} if the list changed as a result of the call
   * @throws NullPointerException if {@code elements} is {@code null}
   * @throws IndexOutOfBoundsException if {@code from} or {@code to} is out of range,
   *   or {@code from > to}
   */
  default boolean replaceRange(long from, long to, Collection<? extends T> elements) {
    Objects.requireNonNull(elements, "elements");
    Objects.checkFromToIndex(from, to, size());

    if(elements.isEmpty() && from == to) {
      return false;
    }

    for(long index = to; index > from; index--) {
      remove(index - 1);
    }

    addAll(from, elements);

    return true;
  }

  /**
   * Removes all elements that match the given predicate.
   * <p>
   * The default implementation removes matching elements one by one.
   * Implementations may override this to publish a single transition.
   * <p>
   * If the filter throws, changes made before the exception remain and are
   * included in the resulting transition, or in the active batch. Wrap the call
   * in {@link #batch(Runnable)} to make the operation atomic; a failing batch
   * discards only the changes made within it.
   *
   * @param filter the predicate used to select elements to remove, cannot be {@code null}
   * @return {@code true} if the list changed as a result of the call
   * @throws NullPointerException if {@code filter} is {@code null}
   */
  default boolean removeIf(Predicate<? super T> filter) {
    Objects.requireNonNull(filter, "filter");

    boolean changed = false;

    for(long index = size(); index-- > 0;) {
      if(filter.test(get(index))) {
        remove(index);
        changed = true;
      }
    }

    return changed;
  }

  /**
   * Replaces each element with the result of applying the given operator.
   * <p>
   * The default implementation applies the operator to each element in order.
   * Implementations may override this to publish a single transition.
   * <p>
   * If the operator throws, changes made before the exception remain and are
   * included in the resulting transition, or in the active batch. Wrap the call
   * in {@link #batch(Runnable)} to make the operation atomic; a failing batch
   * discards only the changes made within it.
   *
   * @param operator the operator to apply, cannot be {@code null}
   * @throws NullPointerException if {@code operator} is {@code null}
   */
  default void replaceAll(UnaryOperator<T> operator) {
    Objects.requireNonNull(operator, "operator");

    for(long index = 0; index < size(); index++) {
      set(index, operator.apply(get(index)));
    }
  }

  /**
   * Returns the element at the given index.
   *
   * @param index the index of the element
   * @return the element, can be {@code null}
   * @throws IndexOutOfBoundsException if {@code index} is negative or not less than {@link #size()}
   */
  T get(long index);

  /**
   * Replaces the element at the given index.
   * <p>
   * Setting an element equal to the one already present has no effect and does
   * not publish a transition.
   *
   * @param index the index of the element to replace
   * @param element the replacement element, can be {@code null} if the domain allows null
   * @return the previous element, can be {@code null}
   * @throws IndexOutOfBoundsException if {@code index} is negative or not less than {@link #size()}
   */
  T set(long index, T element);

  /**
   * Inserts an element at the given index.
   *
   * @param index the insertion index, from {@code 0} to {@link #size()} inclusive
   * @param element the element to insert, can be {@code null} if the domain allows null
   * @throws IndexOutOfBoundsException if {@code index} is negative or greater than {@link #size()}
   */
  void add(long index, T element);

  /**
   * Removes and returns the element at the given index.
   *
   * @param index the index of the element to remove
   * @return the removed element, can be {@code null}
   * @throws IndexOutOfBoundsException if {@code index} is negative or not less than {@link #size()}
   */
  T remove(long index);
}
