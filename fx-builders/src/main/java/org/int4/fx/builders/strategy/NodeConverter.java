package org.int4.fx.builders.strategy;

import javafx.scene.Node;
import javafx.scene.control.Label;

import org.int4.fx.builders.context.BuildContexts;

class NodeConverter {
  static Node toNode(Object content) {
    return switch(content) {
      case Node n -> n;
      case String s -> {
        Label label = new Label();

        BuildContexts.activeContext().resolve(TextStrategy::base).apply(label, s, label::setText);

        yield label;
      }
      default -> throw new IllegalArgumentException("Unsupported child element: " + content);
    };
  }
}
