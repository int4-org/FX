package org.int4.fx.builders.menu;

import javafx.scene.control.CheckMenuItem;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.model.BooleanModel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CheckMenuItemBuilderTest {

  @Test
  void shouldConfigureSelectionAndStyleClasses() {
    CheckMenuItem item = new CheckMenuItemBuilder("check")
      .text("Word Wrap")
      .selected()
      .build();

    assertThat(item.getText()).isEqualTo("Word Wrap");
    assertThat(item.getStyleClass()).contains("check");
    assertThat(item.isSelected()).isTrue();
  }

  @Test
  void modelShouldControlSelection() {
    BooleanModel model = BooleanModel.of();
    CheckMenuItem item = new CheckMenuItemBuilder()
      .model(model)
      .build();

    assertThat(item.isSelected()).isFalse();

    item.setSelected(true);

    assertThat(model.get()).isTrue();

    model.set(false);

    assertThat(item.isSelected()).isFalse();
  }

  @Test
  void modelShouldProvideInitialSelection() {
    CheckMenuItem item = new CheckMenuItemBuilder()
      .model(BooleanModel.of(true))
      .build();

    assertThat(item.isSelected()).isTrue();
  }

  @Test
  void inapplicableModelShouldHideItem() {
    CheckMenuItem item = new CheckMenuItemBuilder()
      .model(BooleanModel.of(false, Domain.inapplicable()))
      .build();

    assertThat(item.isVisible()).isFalse();
  }
}
