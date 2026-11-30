/**
 * Service-provider interfaces for the fluent JavaFX builders.
 * <p>
 * This package defines {@link org.int4.fx.builders.spi.Buildable}, the common
 * completion contract implemented by builders that create nodes as well as
 * builders that create non-node objects such as menu items.
 * <p>
 * Type-specific marker interfaces identify what a builder produces where the
 * distinction matters during build-time resolution. Applications can implement
 * these interfaces to integrate custom builders with the framework's content and
 * item resolution.
 */
package org.int4.fx.builders.spi;
