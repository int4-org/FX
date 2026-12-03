package org.int4.fx.builders.control;

import java.util.concurrent.atomic.AtomicReference;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;

import org.int4.fx.builders.menu.MenuItemBuilder;
import org.int4.fx.builders.menu.RadioButtonsBuilder;
import org.int4.fx.values.model.ChoiceModel;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

class MenuButtonBuilderTest extends FXTest {

  @Test
  void shouldAcceptPlainAndBuilderItems() {
    MenuItem plain = new MenuItem("Plain");

    MenuButton button = new MenuButtonBuilder()
      .items(new MenuItemBuilder().text("Open"), plain, null)
      .build();

    assertThat(button.getItems()).extracting(MenuItem::getText).containsExactly("Open", "Plain");
  }

  @Test
  void withShouldBuildButtonWithItems() {
    MenuButton button = new MenuButtonBuilder()
      .with(new MenuItemBuilder().text("Open"), new MenuItem("Close"));

    assertThat(button.getItems()).extracting(MenuItem::getText).containsExactly("Open", "Close");
  }

  @Test
  void shouldSupportModelBackedRadioGroup() {
    ChoiceModel<String> model = ChoiceModel.withInitial("S", "S", "M", "L");

    MenuButton button = new MenuButtonBuilder().items(
      new MenuItem("Open"),
      new RadioButtonsBuilder().model(model)
    ).build();

    Event.fireEvent(button, new Event(MenuButton.ON_SHOWING));

    assertThat(button.getItems()).hasSize(5);
    assertThat(((RadioMenuItem)button.getItems().get(4)).isSelected()).isFalse();

    model.setValue("L");

    assertThat(((RadioMenuItem)button.getItems().get(4)).isSelected()).isTrue();
  }

  @Test
  void shouldConfigureShowingAndHidingHandlers() {
    EventHandler<Event> handler = event -> {};

    MenuButton button = new MenuButtonBuilder()
      .onShowing(handler)
      .onShown(handler)
      .onHiding(handler)
      .onHidden(handler)
      .build();

    assertThat(button.getOnShowing()).isSameAs(handler);
    assertThat(button.getOnShown()).isSameAs(handler);
    assertThat(button.getOnHiding()).isSameAs(handler);
    assertThat(button.getOnHidden()).isSameAs(handler);
  }

  @Test
  void nodeEventHandlerShouldReceiveTheButton() {
    AtomicReference<MenuButton> observed = new AtomicReference<>();

    MenuButton button = new MenuButtonBuilder()
      .onShowing((node, event) -> observed.set(node))
      .build();

    button.getOnShowing().handle(Mockito.mock(Event.class));

    assertThat(observed.get()).isSameAs(button);
  }
}
