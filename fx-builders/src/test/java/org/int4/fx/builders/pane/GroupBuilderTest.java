package org.int4.fx.builders.pane;

import java.util.concurrent.atomic.AtomicReference;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GroupBuilderTest {

  @BeforeAll
  static void beforeAll() {
    try {
      Platform.startup(() -> {});
    }
    catch(IllegalStateException e) {
      // ignore
    }
  }

  @Test
  void mouseHandlerShouldReceiveTheNode() {
    AtomicReference<Group> observed = new AtomicReference<>();

    Group group = new GroupBuilder()
      .onMouseClicked((node, event) -> observed.set(node))
      .build();

    group.getOnMouseClicked().handle(Mockito.mock(MouseEvent.class));

    assertThat(observed.get()).isSameAs(group);
  }

  @Test
  void scrollHandlerShouldReceiveTheNode() {
    AtomicReference<Group> observed = new AtomicReference<>();

    Group group = new GroupBuilder()
      .onScroll((node, event) -> observed.set(node))
      .build();

    group.getOnScroll().handle(Mockito.mock(ScrollEvent.class));

    assertThat(observed.get()).isSameAs(group);
  }

  @Test
  void unsupportedChildShouldThrow() {
    assertThatThrownBy(() -> new GroupBuilder().nodes(new Object()).build())
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("Unsupported");
  }
}
