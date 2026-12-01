package org.int4.fx.builders.menu;

import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RadioMenuItemBuilderTest {

  @Test
  void shouldConfigureManualGroupAndSelection() {
    ToggleGroup group = new ToggleGroup();

    RadioMenuItem first = new RadioMenuItemBuilder("radio")
      .text("First")
      .toggleGroup(group)
      .selected(true)
      .build();

    RadioMenuItem second = new RadioMenuItemBuilder()
      .text("Second")
      .toggleGroup(group)
      .build();

    assertThat(first.getStyleClass()).contains("radio");
    assertThat(first.getToggleGroup()).isSameAs(group);
    assertThat(first.isSelected()).isTrue();
    assertThat(second.isSelected()).isFalse();

    second.setSelected(true);

    assertThat(group.getSelectedToggle()).isSameAs(second);
  }
}
