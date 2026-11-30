package org.int4.fx.builders.control;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;

import org.int4.fx.builders.context.BuildContext;
import org.int4.fx.builders.menu.MenuBuilder;
import org.int4.fx.builders.strategy.MenusStrategy;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MenuBarBuilderTest extends FXTest {

  @Test
  void shouldCreateMenuBarWithStyleClassesAndMenus() {
    Menu file = new Menu("File");
    Menu edit = new Menu("Edit");

    MenuBar menuBar = new MenuBarBuilder("main").menus(file, edit).build();

    assertThat(menuBar.getStyleClass()).contains("main");
    assertThat(menuBar.getMenus()).containsExactly(file, edit);
  }

  @Test
  void menusShouldSkipNullElements() {
    Menu file = new Menu("File");

    MenuBar menuBar = new MenuBarBuilder().menus(file, null).build();

    assertThat(menuBar.getMenus()).containsExactly(file);
  }

  @Test
  void menusShouldAcceptMenuBuilders() {
    MenuBar menuBar = new MenuBarBuilder()
      .menus(new MenuBuilder().text("File"))
      .build();

    assertThat(menuBar.getMenus()).extracting(Menu::getText).containsExactly("File");
  }

  @Test
  void withShouldBuildMenuBarWithMenus() {
    MenuBar menuBar = new MenuBarBuilder()
      .with(new MenuBuilder().text("File"), new Menu("Edit"));

    assertThat(menuBar.getMenus()).extracting(Menu::getText).containsExactly("File", "Edit");
  }

  @Test
  void shouldUseCustomMenusStrategy() {
    MenusStrategy strings = (owner, menus, setter) -> setter.accept(
      menus.stream().map(menu -> new Menu(String.valueOf(menu))).toList()
    );

    MenuBar menuBar = new MenuBarBuilder()
      .menus("File", "Edit")
      .build(BuildContext.of(strings));

    assertThat(menuBar.getMenus()).extracting(Menu::getText).containsExactly("File", "Edit");
  }

  @Test
  void useSystemMenuBarShouldEnableIt() {
    MenuBar menuBar = new MenuBarBuilder().useSystemMenuBar().build();

    assertThat(menuBar.isUseSystemMenuBar()).isTrue();
  }

  @Test
  void useSystemMenuBarShouldAcceptExplicitValue() {
    MenuBar menuBar = new MenuBarBuilder().useSystemMenuBar(true).build();

    assertThat(menuBar.isUseSystemMenuBar()).isTrue();
  }

  @Test
  void shouldRejectNullMenusArray() {
    MenuBarBuilder builder = new MenuBarBuilder();

    assertThatThrownBy(() -> builder.menus((Object[])null))
      .isInstanceOf(NullPointerException.class);
  }
}
