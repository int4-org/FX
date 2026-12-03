package org.int4.fx.samples;

import java.util.List;
import java.util.Objects;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import org.int4.fx.builders.Scenes;
import org.int4.fx.core.util.StyleSheets;
import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.IndexedView;
import org.int4.fx.values.domain.ListEditor;
import org.int4.fx.values.model.BooleanModel;
import org.int4.fx.values.model.ChoiceModel;
import org.int4.fx.values.model.StringModel;

import static org.int4.fx.builders.CoreFX.FX;

/**
 * Sample application showcasing the menu builder API, in particular
 * model-backed radio button groups.
 * <p>
 * The application demonstrates:
 * <ul>
 *   <li>A {@link javafx.scene.control.MenuBar} built entirely with {@code FX}</li>
 *   <li>Plain, check and separator menu items</li>
 *   <li>Multiple model-backed radio groups in one menu</li>
 *   <li>A group made inapplicable by another model (the theme group)</li>
 *   <li>A group backed by a {@link ListEditor} whose domain can grow, shrink
 *       and become empty at runtime</li>
 *   <li>A limit that produces a visible overflow item</li>
 *   <li>A {@link javafx.scene.control.MenuButton} sharing the layout model</li>
 * </ul>
 * <p>
 * Open the {@code View} menu and use the controls below it. Toggle the theme
 * group on and off to see the remaining groups stack without stray separators,
 * and add, remove or clear layout options to see a group disappear and return.
 */
public class MenuSampleApplication extends Application {

  /**
   * Main method.
   *
   * @param args arguments from the commandline, if any
   */
  public static void main(String[] args) {
    Application.launch(args);
  }

  /**
   * Constructs a new instance.
   */
  public MenuSampleApplication() {
  }

  @Override
  public void start(Stage primaryStage) {

    /*
     * Models backing the menu. The theme group can be made inapplicable, the
     * zoom group has more options than its limit, and the layout group is
     * backed by an editable list domain:
     */

    BooleanModel showTheme = BooleanModel.of(true);
    BooleanModel showSidebar = BooleanModel.of(true);
    BooleanModel showConsole = BooleanModel.of(false);

    Domain<Theme> themeOptions = Domain.of(Theme.values());
    ChoiceModel<Theme> theme = ChoiceModel.of(Theme.SYSTEM, themeOptions);
    ChoiceModel<Zoom> zoom = ChoiceModel.of(Zoom.PERCENT_100, Domain.of(Zoom.values()));

    ListEditor<String> layouts = Domain.from(List.of("Compact", "Comfortable", "Spacious")).editor();
    ChoiceModel<String> layout = ChoiceModel.of(layouts);

    layout.setValue("Comfortable");

    StringModel newLayout = StringModel.nullable();
    StringModel status = StringModel.of("Ready");

    /*
     * Toggling the theme group is expressed as making the model inapplicable:
     */

    showTheme.subscribe(() -> theme.setDomain(
      Boolean.TRUE.equals(showTheme.getValue()) ? themeOptions : Domain.inapplicable()
    ));

    /*
     * Build the menu bar and UI:
     */

    Scene scene = Scenes.create(FX.border("root")
      .top(FX.vbox("header").nodes(
        FX.menuBar("main-menu").menus(
          FX.menu().text("_File").items(
            FX.menuItem().text("New")
              .accelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN))
              .onAction(e -> status.set("New document")),
            FX.menuItem().text("Open...")
              .accelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.SHORTCUT_DOWN))
              .onAction(e -> status.set("Open document")),
            FX.menuItem().text("Save")
              .accelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN))
              .onAction(e -> status.set("Saved")),
            FX.separatorMenuItem(),
            FX.menuItem().text("Exit").onAction(e -> Platform.exit())
          ),
          FX.menu().text("_View").items(
            FX.menuItem().text("Reset View").onAction(e -> {
              theme.setValue(Theme.SYSTEM);
              zoom.setValue(Zoom.PERCENT_100);
              status.set("View reset");
            }),
            FX.radioButtons().model(theme).label(Theme::displayName),
            FX.radioButtons().model(zoom).limit(4).label(Zoom::displayName),
            FX.radioButtons().model(layout),
            FX.separatorMenuItem(),
            FX.checkMenuItem().text("Show Sidebar").model(showSidebar),
            FX.checkMenuItem().text("Show Console").model(showConsole),
            FX.menuItem().text("Full Screen").onAction(e -> {
              primaryStage.setFullScreen(!primaryStage.isFullScreen());
              status.set("Full screen: " + primaryStage.isFullScreen());
            })
          ),
          FX.menu().text("_Help").items(
            FX.menuItem().text("About").onAction(e ->
              new Alert(AlertType.INFORMATION, "Menu radio group sample").showAndWait()
            )
          )
        ),
        FX.hbox("toolbar").nodes(
          FX.menuButton().text("Quick Layout").items(
            FX.menuItem().text("Reset to first option").onAction(e -> selectFirstLayout(layouts, layout)),
            FX.radioButtons().model(layout)
          ),
          FX.checkBox().text("Show theme group").model(showTheme),
          FX.checkBox().text("Show Sidebar").model(showSidebar)
        )
      ))
      .center(FX.vbox("content").nodes(
        FX.label("title").text("Menu radio group showcase"),
        FX.label("hint")
          .text(
            "Open the View menu to see three adjacent radio groups. "
              + "The theme group disappears when its model is inapplicable; "
              + "the layout group can be grown, shrunk or cleared below."
          )
          .wrapText(),
        FX.hbox("values").nodes(
          FX.label().text(theme.map(value -> "Theme: " + (value == null ? "(hidden)" : value.displayName()))),
          FX.label().text(zoom.map(value -> "Zoom: " + (value == null ? "(none)" : value.displayName()))),
          FX.label().text(layout.map(value -> "Layout: " + (value == null ? "(none)" : value)))
        ),
        FX.hbox("controls").nodes(
          FX.button().text("Zoom 200%").onAction(e -> zoom.setValue(Zoom.PERCENT_200)),
          FX.button().text("Reset zoom").onAction(e -> zoom.setValue(Zoom.PERCENT_100)),
          FX.textField().promptText("New layout option").model(newLayout),
          FX.button().text("Add layout option").onAction(e -> addLayout(newLayout, layouts, layout, status)),
          FX.button().text("Remove last layout option").onAction(e -> removeLastLayout(layouts, layout, status)),
          FX.button().text("Clear layout options").onAction(e -> {
            layouts.clear();
            status.set("All layout options removed");
          })
        )
      ))
      .bottom(FX.label("status").text(status))
    );

    scene.getStylesheets().add(StyleSheets.inline(
      """
      .header {
        -fx-spacing: 0;
      }

      .toolbar {
        -fx-padding: 0.5em 1em;
        -fx-spacing: 0.75em;
        -fx-alignment: center-left;
      }

      .content {
        -fx-spacing: 1em;
        -fx-padding: 1em;
      }

      .title {
        -fx-font-size: 1.4em;
        -fx-font-weight: bold;
      }

      .hint {
        -fx-text-fill: #555555;
        -fx-max-width: 40em;
      }

      .values {
        -fx-spacing: 1.5em;
      }

      .controls {
        -fx-spacing: 0.5em;
        -fx-alignment: center-left;
      }

      .status {
        -fx-padding: 0.5em 1em 1em 1em;
        -fx-text-fill: #333333;
      }
      """
    ));

    primaryStage.setTitle("Menu Sample");
    primaryStage.setScene(scene);
    primaryStage.sizeToScene();
    primaryStage.show();
  }

  private static void addLayout(StringModel newLayout, ListEditor<String> layouts, ChoiceModel<String> layout, StringModel status) {
    String value = newLayout.getValue();

    if(value == null || value.isBlank()) {
      status.set("Enter a layout option first");

      return;
    }

    String trimmed = value.trim();

    if(layouts.getDomain().contains(trimmed)) {
      status.set("Layout option already exists: " + trimmed);

      return;
    }

    layouts.add(trimmed);
    layout.setValue(trimmed);
    newLayout.set(null);
    status.set("Added layout option: " + trimmed);
  }

  private static void removeLastLayout(ListEditor<String> layouts, ChoiceModel<String> layout, StringModel status) {
    if(layouts.size() <= 1) {
      status.set("At least one layout option is kept");

      return;
    }

    String removed = layouts.removeLast();

    if(Objects.equals(removed, layout.getValue())) {
      selectFirstLayout(layouts, layout);
    }

    status.set("Removed layout option: " + removed);
  }

  private static void selectFirstLayout(ListEditor<String> layouts, ChoiceModel<String> layout) {
    if(layouts.size() > 0) {
      IndexedView<String> view = layouts.getDomain().requireView(IndexedView.class);

      layout.setValue(view.get(0));
    }
  }

  /**
   * Theme options for the first radio group.
   */
  private enum Theme {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Follow system");

    private final String displayName;

    Theme(String displayName) {
      this.displayName = displayName;
    }

    String displayName() {
      return displayName;
    }
  }

  /**
   * Zoom options for the second radio group. The group's limit hides the last
   * two options behind an overflow item until one of them is selected.
   */
  private enum Zoom {
    PERCENT_50("50%"),
    PERCENT_75("75%"),
    PERCENT_100("100%"),
    PERCENT_125("125%"),
    PERCENT_150("150%"),
    PERCENT_200("200%");

    private final String displayName;

    Zoom(String displayName) {
      this.displayName = displayName;
    }

    String displayName() {
      return displayName;
    }
  }
}
