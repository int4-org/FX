package org.int4.fx.controls.image.source;

/**
 * An {@link ImageSource} with a known size for which no pixels are available
 * yet.
 * <p>
 * This is used to reserve layout space until a real image source is available.
 */
public sealed interface PlaceholderImageSource extends ImageSource permits PlaceholderImageSourceImpl {}
