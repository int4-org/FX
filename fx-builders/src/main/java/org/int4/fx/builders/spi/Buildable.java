package org.int4.fx.builders.spi;

import org.int4.fx.builders.context.BuildContext;

/**
 * Builder capable of creating an instance of type {@code T}.
 *
 * @param <T> the type being built
 */
public interface Buildable<T> {

  /**
   * Completes the builder, using a default context, and creates a new instance
   * of type {@code T}.
   *
   * @return a new instance of type {@code T}, never {@code null}
   */
  default T build() {
    return build(null);
  }

  /**
   * Completes the builder, using the given context for the builder (and nested
   * builders), and creates a new type {@code T}.
   *
   * @param context a {@link BuildContext}, can be {@code null}
   * @return a new type {@code T}, never {@code null}
   */
  T build(BuildContext context);
}
