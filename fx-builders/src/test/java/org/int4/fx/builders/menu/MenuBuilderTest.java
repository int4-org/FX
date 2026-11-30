package org.int4.fx.builders.menu;

import java.util.concurrent.atomic.AtomicBoolean;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

import org.int4.fx.builders.common.NodeBuilder;
import org.int4.fx.builders.context.BuildContext;
import org.int4.fx.builders.context.BuildContexts;
import org.int4.fx.builders.strategy.MenuItemsStrategy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MenuBuilderTest {

  @Test
  void shouldAcceptPlainAndBuilderItems() {
    Menu existing = new Menu("Existing");

    Menu menu = new MenuBuilder()
      .text("File")
      .items(
        new MenuItemBuilder().text("Open"),
        existing,
        new MenuBuilder().text("Recent"),
        null
      )
      .build();

    assertThat(menu.getText()).isEqualTo("File");
    assertThat(menu.getItems()).hasSize(3);
    assertThat(menu.getItems().get(0).getText()).isEqualTo("Open");
    assertThat(menu.getItems().get(1)).isSameAs(existing);
    assertThat(menu.getItems().get(2).getText()).isEqualTo("Recent");
  }

  @Test
  void shouldRejectUnsupportedItems() {
    assertThatThrownBy(() -> new MenuBuilder().items("Open").build())
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("Unsupported menu item");
  }

  @Test
  void shouldUseAnExplicitBuildContext() {
    Menu menu = new MenuBuilder()
      .items("Open", "Close")
      .build(BuildContext.of(textItems()));

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly("Open", "Close");
  }

  @Test
  void shouldUseTheActiveBuildContext() {
    Menu menu = BuildContexts.with(
      BuildContext.of(textItems()),
      () -> new MenuBuilder().items("Open").build()
    );

    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly("Open");
  }

  @Test
  void withShouldBuildMenuWithItems() {
    Menu menu = new MenuBuilder()
      .text("File")
      .with(new MenuItemBuilder().text("Open"), new MenuItem("Close"));

    assertThat(menu.getText()).isEqualTo("File");
    assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly("Open", "Close");
  }

  @Test
  void shouldConfigureMenuItem() {
    Group graphic = new Group();
    KeyCombination accelerator = new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN);

    MenuItem item = new MenuItemBuilder("menu-item")
      .text("Open")
      .id("open")
      .style("extra")
      .disable()
      .visible(false)
      .accelerator(accelerator)
      .mnemonicParsing(false)
      .graphic(graphic)
      .userData("data")
      .build();

    assertThat(item.getStyleClass()).contains("menu-item", "extra");
    assertThat(item.getText()).isEqualTo("Open");
    assertThat(item.getId()).isEqualTo("open");
    assertThat(item.isDisable()).isTrue();
    assertThat(item.isVisible()).isFalse();
    assertThat(item.getAccelerator()).isSameAs(accelerator);
    assertThat(item.isMnemonicParsing()).isFalse();
    assertThat(item.getGraphic()).isSameAs(graphic);
    assertThat(item.getUserData()).isEqualTo("data");
  }

  @Test
  void shouldBuildGraphicFromNodeBuilder() {
    NodeBuilder<Group> graphic = context -> new Group();

    MenuItem item = new MenuItemBuilder().graphic(graphic).build();

    assertThat(item.getGraphic()).isInstanceOf(Group.class);
  }

  @Test
  void shouldInvokeActionHandler() {
    AtomicBoolean fired = new AtomicBoolean();

    MenuItem item = new MenuItemBuilder()
      .onAction(event -> fired.set(true))
      .build();

    item.fire();

    assertThat(fired).isTrue();
  }

  @Test
  void styleProviderShouldUpdateStyleClass() {
    SimpleStringProperty style = new SimpleStringProperty();

    MenuItem item = new MenuItemBuilder()
      .styleProvider(style)
      .build();

    style.set("active");

    assertThat(item.getStyleClass()).contains("active");

    style.set("inactive");

    assertThat(item.getStyleClass()).contains("inactive").doesNotContain("active");
  }

  @Test
  void shouldConfigureMenuEventHandlers() {
    EventHandler<Event> handler = event -> {};

    Menu menu = new MenuBuilder()
      .onShowing(handler)
      .onShown(handler)
      .onHiding(handler)
      .onHidden(handler)
      .build();

    assertThat(menu.getOnShowing()).isSameAs(handler);
    assertThat(menu.getOnShown()).isSameAs(handler);
    assertThat(menu.getOnHiding()).isSameAs(handler);
    assertThat(menu.getOnHidden()).isSameAs(handler);
  }

  private static MenuItemsStrategy textItems() {
    return (owner, items, setter) -> setter.accept(
      items.stream().map(item -> new MenuItem(String.valueOf(item))).toList()
    );
  }
}
