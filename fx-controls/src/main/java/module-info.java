/**
 * Provides specialized JavaFX controls, image display components, validation
 * infrastructure, and marker overlays.
 * <p>
 * This module contains custom JavaFX components that integrate with the
 * builder and core modules to provide high-level UI features:
 * <ul>
 *   <li>Layout friendly image regions that report their intrinsic size before
 *       any pixels are loaded, together with image source factories.</li>
 *   <li>Image cache contracts and an in-memory cache implementation that shares
 *       concurrent decodes and keeps decoded images per source and target
 *       size.</li>
 *   <li>Validation overlays, marker panes, and resizable panes.</li>
 * </ul>
 * <p>
 * The image support is split across the {@code org.int4.fx.controls.image},
 * {@code org.int4.fx.controls.image.source}, {@code org.int4.fx.controls.image.cache},
 * and {@code org.int4.fx.controls.image.memory} packages, which separate the
 * controls, the source model, the cache contracts, and the cache implementation.

 */
module org.int4.fx.controls {
  requires transitive org.int4.fx.builders;
  requires transitive org.int4.fx.core;

  exports org.int4.fx.controls;
  exports org.int4.fx.controls.image;
  exports org.int4.fx.controls.image.cache;
  exports org.int4.fx.controls.image.memory;
  exports org.int4.fx.controls.image.source;
  exports org.int4.fx.controls.validation;
  exports org.int4.fx.controls.marker;
}

