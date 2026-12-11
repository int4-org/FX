package org.int4.fx.controls.image;

import java.util.Objects;

import javafx.beans.value.ObservableValue;

import org.int4.fx.builders.context.BuildContext;
import org.int4.fx.controls.image.cache.ImageCache;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;

/**
 * Builder for {@link ImageSourceRegion} instances.
 */
public final class ImageSourceRegionBuilder extends AbstractImageRegionBuilder<ImageSourceRegion, ImageSourceRegionBuilder> {

  /**
   * Creates a new builder with the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if {@code styleClasses} is {@code null}
   */
  public ImageSourceRegionBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Binds the image source to the given observable value.
   * <p>
   * By default the source is not bound.
   *
   * @param source the source observable, cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if {@code source} is {@code null}
   * @see ImageSourceRegion#sourceProperty()
   */
  public ImageSourceRegionBuilder source(ObservableValue<? extends ImageSource> source) {
    Objects.requireNonNull(source, "source");

    return apply(c -> c.sourceProperty().bind(source));
  }

  /**
   * Sets the image source.
   * <p>
   * The default is {@code null}.
   *
   * @param source the source, may be {@code null}
   * @return the fluent builder, never {@code null}
   * @see ImageSourceRegion#setSource(ImageSource)
   */
  public ImageSourceRegionBuilder source(ImageSource source) {
    return apply(c -> c.setSource(source));
  }

  /**
   * Sets the image cache.
   * <p>
   * The default is the shared in-memory cache, see
   * {@link org.int4.fx.controls.image.memory.MemoryImageCache#shared()}.
   *
   * @param cache the cache, may be {@code null}
   * @return the fluent builder, never {@code null}
   * @see ImageSourceRegion#setImageCache(ImageCache)
   */
  public ImageSourceRegionBuilder imageCache(ImageCache cache) {
    return apply(c -> c.setImageCache(cache));
  }

  /**
   * Sets the maximum size to decode at.
   * <p>
   * The default is {@code null}, which uses the source's advertised size.
   *
   * @param maxDecodeSize the maximum size, may be {@code null}
   * @return the fluent builder, never {@code null}
   * @see ImageSourceRegion#setMaxDecodeSize(ImageSize)
   */
  public ImageSourceRegionBuilder maxDecodeSize(ImageSize maxDecodeSize) {
    return apply(c -> c.setMaxDecodeSize(maxDecodeSize));
  }

  @Override
  public ImageSourceRegion build(BuildContext context) {
    return initialize(context, new ImageSourceRegion());
  }
}
