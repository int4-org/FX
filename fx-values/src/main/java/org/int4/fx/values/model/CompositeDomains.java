package org.int4.fx.values.model;

import java.util.List;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.Membership;
import org.int4.fx.values.domain.Rule;

/**
 * Helpers for composing the domains used by list-shaped composite models.
 */
final class CompositeDomains {

  /**
   * Creates the effective domain of a list value from a composite domain and
   * an element domain.
   * <p>
   * A value is a member of the returned domain when the composite domain
   * accepts the list and every element of the list is accepted by the element
   * domain. If either domain is inapplicable, the effective domain is
   * inapplicable as well. The returned domain allows {@code null} when the
   * composite domain does.
   *
   * @param <T> the element type
   * @param compositeDomain the domain for the list as a whole, cannot be {@code null}
   * @param elementDomain the domain for individual elements, cannot be {@code null}
   * @return the effective domain, never {@code null}
   */
  static <T> Domain<List<T>> effective(Domain<List<T>> compositeDomain, Domain<T> elementDomain) {
    if(compositeDomain.equals(Domain.inapplicable()) || elementDomain.equals(Domain.inapplicable())) {
      return Domain.inapplicable();
    }

    Domain<List<T>> domain = Domain.where(new Rule<List<T>>() {
      @Override
      public Membership evaluate(List<T> items) {
        Membership compositeMembership = compositeDomain.evaluate(items);

        if(!compositeMembership.isMember()) {
          return compositeMembership;
        }

        for(T item : items) {
          Membership elementMembership = elementDomain.evaluate(item);

          if(!elementMembership.isMember()) {
            return elementMembership;
          }
        }

        return Membership.MEMBER;
      }
    });

    return compositeDomain.allowsNull() ? domain.nullable() : domain;
  }

  private CompositeDomains() {
  }
}
