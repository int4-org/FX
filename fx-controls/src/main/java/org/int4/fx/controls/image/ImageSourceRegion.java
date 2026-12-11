package org.int4.fx.controls.image;

import java.util.function.Consumer;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Window;

import org.int4.fx.controls.image.cache.ImageCache;
import org.int4.fx.controls.image.cache.ImageRequest;
import org.int4.fx.controls.image.cache.ImageState;
import org.int4.fx.controls.image.memory.MemoryImageCache;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;
import org.int4.fx.controls.image.source.PlaceholderImageSource;

/**
 * A layout friendly region that shows an image from an {@link ImageSource}.
 * <p>
 * The region reports the intrinsic size of its source immediately, so it can
 * participate in layout before any pixels are available.
 */
public class ImageSourceRegion extends AbstractImageRegion {
  private static final PseudoClass LOADING = PseudoClass.getPseudoClass("loading");
  private static final PseudoClass FAILED = PseudoClass.getPseudoClass("failed");

  private final ObjectProperty<ImageSource> source = new SimpleObjectProperty<>(this, "source");
  private final ObjectProperty<ImageCache> imageCache = new SimpleObjectProperty<>(this, "imageCache", MemoryImageCache.shared());
  private final ReadOnlyObjectWrapper<ImageState> state = new ReadOnlyObjectWrapper<>(this, "state", new ImageState.Empty());
  private final ObjectProperty<ImageSize> maxDecodeSize = new SimpleObjectProperty<>(this, "maxDecodeSize");

  private ImageRequest imageRequest;
  private ImageSize requestedTarget;
  private long requestGeneration;
  private boolean showing;

  /**
   * Creates a builder for an {@link ImageSourceRegion}, initialising it with
   * the given style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @return a fluent builder, never {@code null}
   * @throws NullPointerException if any argument is {@code null}
   */
  public static ImageSourceRegionBuilder of(String... styleClasses) {
    return new ImageSourceRegionBuilder(styleClasses);
  }

  /**
   * Creates an image source region using the shared image cache.
   */
  public ImageSourceRegion() {
    source.addListener((observable, oldValue, newValue) -> sourceChanged(oldValue, newValue));
    imageCache.addListener(_ -> cacheChanged());
    maxDecodeSize.addListener(_ -> requestForTarget(getImage() != null, true));

    sceneProperty()
      .flatMap(Scene::windowProperty)
      .flatMap(Window::showingProperty)
      .orElse(false)
      .subscribe(this::showingChanged);
  }

  private void showingChanged(boolean showing) {
    this.showing = showing;

    if(showing) {
      requestForTarget(false, false);
    }
    else {
      release();
      setState(new ImageState.Empty());
    }
  }

  /**
   * Returns the source property.
   *
   * @return the source property, never {@code null}
   */
  public final ObjectProperty<ImageSource> sourceProperty() {
    return source;
  }

  /**
   * Returns the current source.
   *
   * @return the source or {@code null}
   */
  public final ImageSource getSource() {
    return source.get();
  }

  /**
   * Sets the image source.
   *
   * @param source the source, may be {@code null}
   */
  public final void setSource(ImageSource source) {
    this.source.set(source);
  }

  /**
   * Returns the image cache property.
   *
   * @return the image cache property, never {@code null}
   */
  public final ObjectProperty<ImageCache> imageCacheProperty() {
    return imageCache;
  }

  /**
   * Returns the current image cache.
   *
   * @return the image cache or {@code null}
   */
  public final ImageCache getImageCache() {
    return imageCache.get();
  }

  /**
   * Sets the image cache.
   *
   * @param cache the cache, may be {@code null}
   */
  public final void setImageCache(ImageCache cache) {
    this.imageCache.set(cache);
  }

  /**
   * Returns the image state property.
   *
   * @return the state property, never {@code null}
   */
  public final ReadOnlyObjectProperty<ImageState> stateProperty() {
    return state.getReadOnlyProperty();
  }

  /**
   * Returns the current image state.
   *
   * @return the state, never {@code null}
   */
  public final ImageState getState() {
    return state.get();
  }

  /**
   * Returns the maximum size to decode at.
   * <p>
   * When {@code null} (the default), the region requests the size advertised by
   * the {@link ImageSource}. When set, the decode size is capped to fit within
   * this maximum, preserving the source's aspect ratio. A maximum larger than
   * the source's intrinsic size has no effect.
   *
   * @return the maximum decode size property, never {@code null}
   */
  public final ObjectProperty<ImageSize> maxDecodeSizeProperty() {
    return maxDecodeSize;
  }

  /**
   * Returns the maximum size to decode at, or {@code null} when the source's
   * advertised size is used.
   *
   * @return the maximum decode size or {@code null}
   */
  public final ImageSize getMaxDecodeSize() {
    return maxDecodeSize.get();
  }

  /**
   * Sets the maximum size to decode at.
   *
   * @param maxDecodeSize the maximum size, may be {@code null} to use the source's advertised size
   */
  public final void setMaxDecodeSize(ImageSize maxDecodeSize) {
    this.maxDecodeSize.set(maxDecodeSize);
  }

  private void sourceChanged(ImageSource oldSource, ImageSource newSource) {
    boolean update = isUpdate(oldSource, newSource);

    release();

    setPreferredSize(newSource == null ? null : newSource.size());

    if(newSource instanceof PlaceholderImageSource) {
      setState(new ImageState.Placeholder());

      return;
    }

    if(!update) {
      setState(newSource == null ? new ImageState.Empty() : new ImageState.Placeholder());
    }
    else if(getImage() == null) {
      setState(new ImageState.Placeholder());
    }

    requestForTarget(update && getImage() != null, oldSource != null);
  }

  private void cacheChanged() {
    release();

    setState(source.get() == null ? new ImageState.Empty() : new ImageState.Placeholder());
    requestForTarget(false, true);
  }

  static boolean isUpdate(ImageSource oldSource, ImageSource newSource) {
    if(oldSource == null || newSource == null) {
      return false;
    }

    Object oldFamily = oldSource.family();
    Object newFamily = newSource.family();

    return oldFamily != null
      && oldFamily.equals(newFamily)
      && oldSource.width() == newSource.width()
      && oldSource.height() == newSource.height();
  }

  private void requestForTarget(boolean keepCurrentImage, boolean fadeInInitial) {
    if(!showing) {
      return;
    }

    ImageSource source = this.source.get();

    if(source == null || imageCache.get() == null) {
      setState(new ImageState.Empty());

      return;
    }

    if(source instanceof PlaceholderImageSource) {
      setState(new ImageState.Placeholder());

      return;
    }

    ImageSize target = targetSize(source);

    if(target.equals(requestedTarget)) {
      return;
    }

    request(target, keepCurrentImage, fadeInInitial);
  }

  ImageSize targetSize(ImageSource source) {
    ImageSize max = maxDecodeSize.get();

    return max == null ? source.size() : source.size().fitWithin(max);
  }

  private void request(ImageSize target, boolean keepCurrentImage, boolean fadeInInitial) {
    release();

    requestedTarget = target;

    long generation = requestGeneration;
    ImageCache cache = this.imageCache.get();
    ImageSource source = this.source.get();

    if(cache == null || source == null) {
      setState(new ImageState.Empty());

      return;
    }

    Consumer<ImageState> listener = newState -> {
      if(generation == requestGeneration) {
        applyState(newState, keepCurrentImage, true);
      }
    };

    this.imageRequest = cache.request(source, target, listener);
    applyState(this.imageRequest.initialState(), keepCurrentImage, fadeInInitial);
  }

  private void applyState(ImageState newState, boolean keepCurrentImage, boolean fadeIn) {
    if(keepCurrentImage && newState instanceof ImageState.Placeholder && getImage() != null) {
      return;
    }

    setState(newState, fadeIn);
  }

  private void release() {
    requestGeneration++;

    if(imageRequest != null) {
      imageRequest.unsubscribe();
      imageRequest = null;
    }

    requestedTarget = null;
  }

  private void setState(ImageState newState) {
    setState(newState, true);
  }

  private void setState(ImageState newState, boolean fadeIn) {
    state.set(newState);

    Image newImage = newState.image();

    if(newImage == null) {
      if(getImage() != null) {
        clearImage();
      }
    }
    else if(newImage != getImage()) {
      showImage(newImage, fadeIn);
    }

    pseudoClassStateChanged(LOADING, newState instanceof ImageState.Temporary);
    pseudoClassStateChanged(FAILED, newState instanceof ImageState.Failed);
  }
}
