package org.int4.fx.builders.menu;

import javafx.scene.Group;
import javafx.scene.control.CustomMenuItem;

import org.int4.fx.builders.common.NodeBuilder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomMenuItemBuilderTest {

  @Test
  void shouldConfigureContentAndHideOnClick() {
    Group content = new Group();

    CustomMenuItem item = new CustomMenuItemBuilder("custom")
      .content(content)
      .hideOnClick(false)
      .build();

    assertThat(item.getStyleClass()).contains("custom");
    assertThat(item.getContent()).isSameAs(content);
    assertThat(item.isHideOnClick()).isFalse();
  }

  @Test
  void shouldBuildContentFromNodeBuilder() {
    NodeBuilder<Group> content = context -> new Group();

    CustomMenuItem item = new CustomMenuItemBuilder()
      .content(content)
      .build();

    assertThat(item.getContent()).isInstanceOf(Group.class);
  }
}
