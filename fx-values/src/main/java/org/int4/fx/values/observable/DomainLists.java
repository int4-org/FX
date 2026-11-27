package org.int4.fx.values.observable;

import javafx.collections.ObservableList;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.DomainSource;
import org.int4.fx.values.domain.IndexedView;
import org.int4.fx.values.internal.DomainListBridge;

/**
 * Factories for presenting domains and domain sources as read-only
 * {@link ObservableList}s.
 * <p>
 * The returned lists are backed by the domain's {@link IndexedView}: a
 * list-backed domain shares its own item list rather than copying it, and
 * other indexed domains are read through their view. A domain without an
 * indexed view is shown as an empty list.
 * <p>
 * The lists are read-only; attempts to modify them fail with
 * {@link UnsupportedOperationException}. Changes must be made through the
 * domain or its editor. Observers should be added on the JavaFX application
 * thread.
 */
public final class DomainLists {

  /**
   * Returns a read-only observable list showing the items of the given domain.
   * <p>
   * The list shows the domain's current item view and does not follow later
   * domains. To follow a domain that can change, use
   * {@link #observable(DomainSource)}.
   *
   * @param <T> the element type
   * @param domain the domain to show, cannot be {@code null}
   * @return a read-only observable list, never {@code null}
   * @throws NullPointerException if {@code domain} is {@code null}
   */
  public static <T> ObservableList<T> observable(Domain<T> domain) {
    return DomainListBridge.of(domain);
  }

  /**
   * Returns a read-only observable list that follows the given source.
   * <p>
   * The list starts at the source's current domain and updates as the source
   * publishes transitions. The subscription lives as long as the source, so
   * create the list once and reuse it rather than calling this method
   * repeatedly for the same source.
   *
   * @param <T> the element type
   * @param source the source to follow, cannot be {@code null}
   * @return a read-only observable list, never {@code null}
   * @throws NullPointerException if {@code source} is {@code null}
   */
  public static <T> ObservableList<T> observable(DomainSource<T> source) {
    return DomainListBridge.link(source);
  }

  private DomainLists() {
  }
}
