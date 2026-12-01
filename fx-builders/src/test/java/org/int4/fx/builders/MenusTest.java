package org.int4.fx.builders;

import javafx.application.Platform;
import javafx.scene.control.SeparatorMenuItem;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MenusTest {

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
  void separatorMenuItemShouldCreateSeparatorWithStyleClasses() {
    SeparatorMenuItem item = Menus.MENUS.separatorMenuItem("separator");

    assertThat(item.getStyleClass()).contains("separator");
  }
}
