package org.int4.fx.controls.image.testsupport;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.image.Image;

import org.int4.fx.controls.image.source.DecodingImageSource;
import org.int4.fx.controls.image.source.ImageKey;
import org.int4.fx.controls.image.source.ImageSize;
import org.int4.fx.controls.image.source.ImageSource;
import org.int4.fx.controls.image.source.ImmediateImageSource;
import org.int4.fx.controls.image.source.PlaceholderImageSource;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class ImageTestSupport {
  private ImageTestSupport() {}

  public static Image image(int width, int height) {
    Image image = mock(Image.class);

    when(image.getWidth()).thenReturn((double)width);
    when(image.getHeight()).thenReturn((double)height);
    when(image.getProgress()).thenReturn(1.0);
    when(image.isError()).thenReturn(false);

    return image;
  }

  public static Image unfinishedImage(int width, int height) {
    Image image = image(width, height);

    when(image.getProgress()).thenReturn(0.5);

    return image;
  }

  public static Image failedImage(IOException cause) {
    Image image = mock(Image.class);

    when(image.isError()).thenReturn(true);
    when(image.getException()).thenReturn(cause);
    when(image.getProgress()).thenReturn(1.0);

    return image;
  }

  public static final class LoadingImage {
    private final SimpleDoubleProperty width = new SimpleDoubleProperty();
    private final SimpleDoubleProperty height = new SimpleDoubleProperty();
    private final SimpleDoubleProperty progress = new SimpleDoubleProperty();
    private final SimpleBooleanProperty error = new SimpleBooleanProperty();
    private final Image image = mock(Image.class);

    public LoadingImage() {
      when(image.widthProperty()).thenReturn(width);
      when(image.heightProperty()).thenReturn(height);
      when(image.progressProperty()).thenReturn(progress);
      when(image.errorProperty()).thenReturn(error);
      when(image.getWidth()).thenAnswer(invocation -> width.get());
      when(image.getHeight()).thenAnswer(invocation -> height.get());
      when(image.getProgress()).thenAnswer(invocation -> progress.get());
      when(image.isError()).thenAnswer(invocation -> error.get());
    }

    public Image image() {
      return image;
    }

    public void dimensions(int width, int height) {
      this.width.set(width);
      this.height.set(height);
    }

    public void progress(double value) {
      progress.set(value);
    }

    public void fail() {
      error.set(true);
    }
  }

  public static PlaceholderImageSource placeholder(ImageKey key, Object family, int width, int height) {
    return ImageSource.placeholder(key, family, width, height);
  }

  public static ImmediateImageSource immediate(String id, Image image) {
    return ImageSource.of(ImageKey.of("test", id), null, image);
  }

  @FunctionalInterface
  public interface SourceDecoder {
    Image decode(ImageSize target) throws IOException;
  }

  public static final class Source implements DecodingImageSource {
    private final ImageKey key;
    private final int width;
    private final int height;
    private final SourceDecoder decoder;
    private final AtomicInteger decodeCount = new AtomicInteger();
    private Object family;

    public Source(String id, int width, int height, SourceDecoder decoder) {
      this.key = ImageKey.of("test", id);
      this.width = width;
      this.height = height;
      this.decoder = decoder;
    }

    public Source withFamily(Object family) {
      this.family = family;

      return this;
    }

    @Override
    public ImageKey key() {
      return key;
    }

    @Override
    public Object family() {
      return family == null ? key() : family;
    }

    @Override
    public int width() {
      return width;
    }

    @Override
    public int height() {
      return height;
    }

    @Override
    public Image decode(int targetWidth, int targetHeight) throws IOException {
      decodeCount.incrementAndGet();

      return decoder.decode(new ImageSize(targetWidth, targetHeight));
    }

    public int decodeCount() {
      return decodeCount.get();
    }
  }

  public static final class ManualExecutor implements Executor {
    private final List<Runnable> tasks = new ArrayList<>();

    @Override
    public void execute(Runnable command) {
      tasks.add(command);
    }

    public void runAll() {
      List<Runnable> copy = new ArrayList<>(tasks);

      tasks.clear();
      copy.forEach(Runnable::run);
    }

    public int size() {
      return tasks.size();
    }
  }
}
