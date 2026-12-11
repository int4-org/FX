package org.int4.fx.controls.image.source;

import java.util.Objects;

/**
 * Stable identity for an image, used as a cache key.
 * <p>
 * The revision must change whenever the content of the image changes. Immutable
 * sources can use revision {@code 0}.
 *
 * @param providerType the type of source that can create the image, cannot be {@code null}
 * @param id the provider specific id, cannot be {@code null}
 * @param revision a revision that changes when the image content changes
 */
public record ImageKey(String providerType, String id, long revision) {

  /**
   * Creates a key with revision {@code 0}.
   *
   * @param providerType the type of source that can create the image, cannot be {@code null}
   * @param id the provider specific id, cannot be {@code null}
   * @return a key, never {@code null}
   */
  public static ImageKey of(String providerType, String id) {
    return new ImageKey(providerType, id, 0);
  }

  /**
   * Constructs a new instance.
   */
  public ImageKey {
    Objects.requireNonNull(providerType, "providerType");
    Objects.requireNonNull(id, "id");

    if(providerType.isBlank()) {
      throw new IllegalArgumentException("providerType cannot be blank");
    }
    if(id.isBlank()) {
      throw new IllegalArgumentException("id cannot be blank");
    }
  }
}
