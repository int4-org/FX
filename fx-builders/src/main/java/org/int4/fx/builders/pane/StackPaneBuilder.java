package org.int4.fx.builders.pane;

import java.util.Objects;

import javafx.scene.layout.StackPane;

import org.int4.fx.builders.common.AbstractPaneBuilder;
import org.int4.fx.builders.context.BuildContext;

/**
 * Builder for {@link StackPane} instances.
 */
public final class StackPaneBuilder extends AbstractPaneBuilder<StackPane, StackPaneBuilder> {

  /**
   * Creates a new builder with optional style classes.
   *
   * @param styleClasses the style classes, cannot be {@code null} but can be empty
   * @throws NullPointerException if any argument is {@code null}
   */
  public StackPaneBuilder(String... styleClasses) {
    super(styleClasses);
  }

  /**
   * Configures the stack pane with the given nodes.
   * <p>
   * By default the stack pane has no children.
   *
   * @param nodes the nodes or other supported objects to add, with {@code null} elements
   *   passed to the active strategy; the base strategy skips them; the array cannot be {@code null}
   * @return the fluent builder, never {@code null}
   * @throws NullPointerException if the nodes array is {@code null}
   * @see StackPane#getChildren()
   */
  public StackPaneBuilder nodes(Object... nodes) {
    Objects.requireNonNull(nodes, "nodes");

    return applyChildrenStrategy(nodes, (n, v) -> n.getChildren().setAll(v));
  }

  /**
   * Creates the stack pane with the given nodes.
   *
   * @param nodes the nodes or other supported objects to add, with {@code null} elements
   *   passed to the active strategy; the base strategy skips them; the array cannot be {@code null}
   * @return the created node, never {@code null}
   * @throws NullPointerException if the nodes array is {@code null}
   * @see StackPane#getChildren()
   */
  public StackPane with(Object... nodes) {
    nodes(nodes);

    return build();
  }

  @Override
  public StackPane build(BuildContext context) {
    return initialize(context, new StackPane());
  }
}
