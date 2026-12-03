package org.int4.fx.builders.menu;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.model.ChoiceModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RadioButtonsBuilderTest {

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
  void shouldContributeContiguousBlockWithSeparator() {
    ChoiceModel<String> model = ChoiceModel.withInitial("M", "S", "M", "L");

    Menu menu = new MenuBuilder().items(
      new MenuItem("Open"),
      new RadioButtonsBuilder().model(model),
      new MenuItem("Close")
    ).build();

    show(menu);

    assertThat(menu.getItems()).hasSize(6);
    assertThat(menu.getItems().get(0).getText()).isEqualTo("Open");
    assertThat(menu.getItems().get(1)).isInstanceOf(SeparatorMenuItem.class);
    assertThat(menu.getItems().subList(2, 5)).extracting(MenuItem::getText).containsExactly("S", "M", "L");
    assertThat(menu.getItems().get(5).getText()).isEqualTo("Close");
    assertThat(((RadioMenuItem)menu.getItems().get(3)).isSelected()).isTrue();
    assertThat(menu.getItems().get(1).isVisible()).isTrue();
  }

  @Test
  void shouldInsertOnlyHiddenAnchorBeforeShowing() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M", "L");

    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(model),
      new MenuItem("Close")
    ).build();

    assertThat(menu.getItems()).hasSize(2);
    assertThat(menu.getItems().get(0)).isInstanceOf(SeparatorMenuItem.class);
    assertThat(menu.getItems().get(0).isVisible()).isFalse();

    show(menu);

    assertThat(menu.getItems()).hasSize(5);
    assertThat(menu.getItems().get(0).isVisible()).isFalse();
    assertThat(menu.getItems().subList(1, 4)).extracting(MenuItem::getText).containsExactly("S", "M", "L");
    assertThat(menu.getItems().get(4).getText()).isEqualTo("Close");
  }

  @Test
  void shouldApplyStyleClassesToRadioItems() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.of("A", "B"));

    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder("group-style").model(model)
    ).build();

    show(menu);

    assertThat(menu.getItems().subList(1, 3)).allSatisfy(item ->
      assertThat(item.getStyleClass()).contains("group-style")
    );
  }

  @Test
  void shouldUseLabelFunction() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M");

    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(model).label(value -> "Size " + value)
    ).build();

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "Size S", "Size M");
  }

  @Test
  void shouldUpdateSelectionWhenModelChangesWhileShown() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M", "L");
    Menu menu = new MenuBuilder().items(new RadioButtonsBuilder().model(model)).build();

    show(menu);
    model.setValue("L");

    assertThat(((RadioMenuItem)menu.getItems().get(1)).isSelected()).isFalse();
    assertThat(((RadioMenuItem)menu.getItems().get(3)).isSelected()).isTrue();
  }

  @Test
  void shouldUpdateModelWhenRadioIsSelected() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M", "L");
    Menu menu = new MenuBuilder().items(new RadioButtonsBuilder().model(model)).build();

    show(menu);
    ((RadioMenuItem)menu.getItems().get(3)).setSelected(true);

    assertThat(model.get()).isEqualTo("L");
  }

  @Test
  void shouldHideGroupWhenModelIsInapplicable() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M");

    model.setDomain(Domain.inapplicable());

    Menu menu = new MenuBuilder().items(
      new MenuItem("Open"),
      new RadioButtonsBuilder().model(model),
      new MenuItem("Close")
    ).build();

    show(menu);

    assertThat(menu.getItems()).hasSize(3);
    assertThat(menu.getItems().get(0).getText()).isEqualTo("Open");
    assertThat(menu.getItems().get(1)).isInstanceOf(SeparatorMenuItem.class);
    assertThat(menu.getItems().get(1).isVisible()).isFalse();
    assertThat(menu.getItems().get(2).getText()).isEqualTo("Close");
  }

  @Test
  void shouldContributeNoItemsWhenDomainHasNoIndexedView() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.any());
    Menu menu = new MenuBuilder().items(
      new MenuItem("Open"),
      new RadioButtonsBuilder().model(model),
      new MenuItem("Close")
    ).build();

    show(menu);

    assertThat(menu.getItems()).hasSize(3);
    assertThat(menu.getItems().get(1)).isInstanceOf(SeparatorMenuItem.class);
    assertThat(menu.getItems().get(1).isVisible()).isFalse();
  }

  @Test
  void shouldBuildOptionsFromCurrentDomainWhenShown() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.of("A", "B"));
    Menu menu = new MenuBuilder().items(new RadioButtonsBuilder().model(model)).build();

    model.setDomain(Domain.of("A", "B", "C"));

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "B", "C");
    assertThat(((RadioMenuItem)menu.getItems().get(1)).isSelected()).isTrue();
  }

  @Test
  void shouldDeferDomainChangeWhileShownUntilHidden() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.of("A", "B"));
    Menu menu = new MenuBuilder().items(new RadioButtonsBuilder().model(model)).build();

    show(menu);
    model.setDomain(Domain.of("A", "B", "C"));

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "B");

    hide(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "B", "C");
  }

  @Test
  void shouldLimitOptionsAndShowOverflow() {
    ChoiceModel<String> model = ChoiceModel.withInitial("A", "A", "B", "C", "D");
    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(model).limit(2)
    ).build();

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "B", "... 2 more");
    assertThat(menu.getItems().get(3).isDisable()).isTrue();
  }

  @Test
  void shouldKeepSelectionVisibleWhenBeyondLimit() {
    ChoiceModel<String> model = ChoiceModel.withInitial("D", "A", "B", "C", "D");
    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(model).limit(2)
    ).build();

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "D", "... 2 more");
    assertThat(((RadioMenuItem)menu.getItems().get(2)).isSelected()).isTrue();
  }

  @Test
  void shouldDeferSelectionChangeBeyondLimitUntilHidden() {
    ChoiceModel<String> model = ChoiceModel.withInitial("A", "A", "B", "C", "D");
    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(model).limit(2)
    ).build();

    show(menu);
    model.setValue("D");

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "B", "... 2 more");

    hide(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(null, "A", "D", "... 2 more");
    assertThat(((RadioMenuItem)menu.getItems().get(2)).isSelected()).isTrue();
  }

  @Test
  void shouldAnchorGroupAfterAnInitiallyEmptyGroup() {
    ChoiceModel<String> first = ChoiceModel.of("A", Domain.of("A", "B"));
    ChoiceModel<String> second = ChoiceModel.of("X", Domain.of("X", "Y"));

    first.setDomain(Domain.inapplicable());

    Menu menu = new MenuBuilder().items(
      new RadioButtonsBuilder().model(first),
      new RadioButtonsBuilder().model(second),
      new MenuItem("Close")
    ).build();

    assertThat(menu.getItems()).hasSize(3);
    assertThat(menu.getItems().get(0).isVisible()).isFalse();
    assertThat(menu.getItems().get(1).isVisible()).isFalse();

    first.setDomain(Domain.of("A", "B"));

    show(menu);

    assertThat(menu.getItems()).hasSize(7);
    assertThat(menu.getItems().get(0).isVisible()).isFalse();
    assertThat(menu.getItems().subList(1, 3)).extracting(MenuItem::getText).containsExactly("A", "B");
    assertThat(menu.getItems().get(3)).isInstanceOf(SeparatorMenuItem.class);
    assertThat(menu.getItems().get(3).isVisible()).isTrue();
    assertThat(menu.getItems().subList(4, 6)).extracting(MenuItem::getText).containsExactly("X", "Y");
    assertThat(menu.getItems().get(6).getText()).isEqualTo("Close");
  }

  @Test
  void shouldDetachGroupsWhenItemsAreReplaced() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.of("A", "B"));
    MenuBuilder builder = new MenuBuilder();

    builder.items(new RadioButtonsBuilder().model(model));
    builder.items(new MenuItem("Only"));

    Menu menu = builder.build();

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly("Only");
  }

  @Test
  void shouldAllowEmptyGroup() {
    Menu menu = new MenuBuilder().items(
      new MenuItem("Open"),
      new RadioButtonsBuilder(),
      new MenuItem("Close")
    ).build();

    show(menu);

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly("Open", "Close");
  }

  @Test
  void shouldValidateConfiguration() {
    assertThatThrownBy(() -> new RadioButtonsBuilder().limit(0))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new RadioButtonsBuilder().model(null))
      .isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> new RadioButtonsBuilder().model(ChoiceModel.of("A")).label(null))
      .isInstanceOf(NullPointerException.class);
  }

  private static void show(Menu menu) {
    Event.fireEvent(menu, new Event(Menu.ON_SHOWING));
  }

  private static void hide(Menu menu) {
    Event.fireEvent(menu, new Event(Menu.ON_HIDDEN));
  }
}
