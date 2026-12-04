package org.int4.fx.builders.pane;

import java.util.Objects;

import javafx.scene.layout.VBox;

import org.int4.fx.builders.common.AbstractPaneBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link VBox} instances.
 */
public final class VBoxBuilder extends AbstractPaneBuilder<VBox, VBoxBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public VBoxBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Configures the vbox with the given nodes.
   * <p>
   * By default the vbox has no children.
   *
   * @param nodes the nodes or other supported objects to add, with {@code null} elements
   *   passed to the active strategy; the base strategy skips them; the array cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if the nodes array is {@code null}
   * @see VBox#getChildren()
   */
  public VBoxBuilder nodes(Object... nodes) {
    Objects.requireNonNull(nodes, "nodes");

    return applyChildrenStrategy(nodes, (n, v) -> n.getChildren().setAll(v));
  }

  /**
   * Creates the vbox with the given nodes.
   *
   * @param nodes the nodes or other supported objects to add, with {@code null} elements
   *   passed to the active strategy; the base strategy skips them; the array cannot be {@code null}
   * @return the created node, never {@code null}
   * @throws NullPointerException if the nodes array is {@code null}
   * @see VBox#getChildren()
   */
  public VBox with(Object... nodes) {
    nodes(nodes);

    return build();
  }

  @Override
  public VBox build(BuildContext context) {
    return initialize(context, new VBox());
  }
}
