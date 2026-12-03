package org.int4.fx.builders.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.event.EventType;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.util.Subscription;

import org.int4.fx.builders.spi.MenuItemGroup;
import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.IndexedView;
import org.int4.fx.values.domain.View;
import org.int4.fx.values.model.WritableModel;

/**
 * Runtime radio button group backed by a model's {@link IndexedView}.
 * <p>
 * The group starts with an invisible separator that acts as the anchor for its
 * block. Its radio items are created the first time the owning menu is shown,
 * and again whenever the domain changed since the previous sync. Domain changes
 * observed while the menu is open are applied when the menu is next hidden.
 * Value changes only update the selected states.
 * <p>
 * The separator is made visible when the group is not the first visible part of
 * the menu.
 *
 * @param <T> the value type of the model
 */
public final class RadioButtonGroup<T> implements MenuItemGroup {
  private final WritableModel<T> model;
  private final Function<? super T, String> label;
  private final int limit;
  private final List<String> styleClasses;
  private final SeparatorMenuItem separator = new SeparatorMenuItem();
  private final ToggleGroup toggleGroup = new ToggleGroup();
  private final List<RadioMenuItem> radios = new ArrayList<>();
  private final List<T> values = new ArrayList<>();

  private EventTarget owner;
  private EventType<Event> showingType;
  private EventType<Event> hiddenType;
  private EventHandler<Event> showingHandler;
  private EventHandler<Event> hiddenHandler;
  private ObservableList<MenuItem> target;
  private SeparatorMenuItem installedSeparator;
  private List<MenuItem> currentItems = List.of();
  private Subscription subscription = Subscription.EMPTY;
  private Domain<T> syncedDomain;
  private boolean syncedApplicable;
  private boolean updating;
  private boolean shown;
  private boolean pendingRebuild;

  /**
   * Constructs a new instance.
   *
   * @param model the model backing the group, cannot be {@code null}
   * @param label a function providing the text for a value, cannot be {@code null}
   * @param limit the maximum number of values shown, must be positive
   * @param styleClasses style classes added to each radio item, cannot be {@code null} but can be empty
   * @throws NullPointerException if {@code model}, {@code label} or {@code styleClasses} is {@code null}
   * @throws IllegalArgumentException if {@code limit} is not positive
   */
  public RadioButtonGroup(WritableModel<T> model, Function<? super T, String> label, int limit, List<String> styleClasses) {
    this.model = Objects.requireNonNull(model, "model");
    this.label = Objects.requireNonNull(label, "label");
    this.styleClasses = List.copyOf(styleClasses);

    if(limit < 1) {
      throw new IllegalArgumentException("limit must be positive: " + limit);
    }

    this.limit = limit;

    separator.setVisible(false);
  }

  @Override
  public List<MenuItem> items() {
    return currentItems;
  }

  @Override
  public SeparatorMenuItem separator() {
    return separator;
  }

  @Override
  public void install(EventTarget owner, ObservableList<MenuItem> target) {
    this.owner = Objects.requireNonNull(owner, "owner");
    this.target = Objects.requireNonNull(target, "target");
    this.installedSeparator = target.contains(separator) ? separator : null;

    showingType = owner instanceof MenuButton ? MenuButton.ON_SHOWING : Menu.ON_SHOWING;
    hiddenType = owner instanceof MenuButton ? MenuButton.ON_HIDDEN : Menu.ON_HIDDEN;
    showingHandler = event -> showing();
    hiddenHandler = event -> hidden();

    owner.addEventHandler(showingType, showingHandler);
    owner.addEventHandler(hiddenType, hiddenHandler);

    updateSeparator();
  }

  @Override
  public void dispose() {
    if(owner != null) {
      owner.removeEventHandler(showingType, showingHandler);
      owner.removeEventHandler(hiddenType, hiddenHandler);
    }

    owner = null;
    target = null;
    installedSeparator = null;
    pendingRebuild = false;
    shown = false;
    unsubscribe();
  }

  /*
   * Subscriptions are deliberately scoped to the menu's showing lifecycle
   * rather than the group's lifetime. Menu items have no scene or detach
   * lifecycle, so a lifetime subscription would let the model retain the
   * menu's items after the menu is discarded. While shown, model changes are
   * pushed: selection is updated in place, while structural changes are
   * deferred until the menu hides to avoid churning an open popup. A lifetime
   * push variant would need weak listeners or an explicit disposal hook.
   */
  private void showing() {
    if(shown) {
      return;
    }

    shown = true;

    sync();

    subscription = Subscription.combine(
      model.subscribe(this::modelChanged),
      model.domain().subscribe(domain -> markPending())
    );
  }

  private void hidden() {
    shown = false;

    unsubscribe();

    if(pendingRebuild) {
      pendingRebuild = false;

      rebuild();
    }
  }

  private void unsubscribe() {
    subscription.unsubscribe();
    subscription = Subscription.EMPTY;
  }

  private void markPending() {
    if(shown) {
      pendingRebuild = true;
    }
  }

  private void sync() {
    if(model.getDomain() != syncedDomain || model.isApplicable() != syncedApplicable || selectionNeedsRebuild()) {
      rebuild();
    }
    else {
      updateState();
    }
  }

  private boolean selectionNeedsRebuild() {
    if(!model.isApplicable() || isSelectionRepresented()) {
      return false;
    }

    IndexedView<T> view = indexedView();

    return view != null && view.indexOf(model.getValue()) >= limit;
  }

  private void modelChanged() {
    if(!shown) {
      return;
    }
    if(model.getDomain() != syncedDomain) {
      pendingRebuild = true;

      return;
    }

    boolean applicable = model.isApplicable();

    if(applicable != syncedApplicable) {
      if(applicable && currentItems.isEmpty()) {
        pendingRebuild = true;

        return;
      }

      syncedApplicable = applicable;

      updateState();

      return;
    }

    if(selectionNeedsRebuild()) {
      pendingRebuild = true;

      return;
    }

    updateState();
  }

  private void updateState() {
    boolean applicable = model.isApplicable();

    for(MenuItem item : currentItems) {
      item.setVisible(applicable);
    }

    updateSeparator();

    if(applicable) {
      updateSelection();
    }
  }

  private void updateSelection() {
    T selected = model.getValue();

    updating = true;

    try {
      for(int i = 0; i < radios.size(); i++) {
        radios.get(i).setSelected(Objects.equals(values.get(i), selected));
      }
    }
    finally {
      updating = false;
    }
  }

  private boolean isSelectionRepresented() {
    T selected = model.getValue();

    for(T value : values) {
      if(Objects.equals(value, selected)) {
        return true;
      }
    }

    return false;
  }

  private void rebuild() {
    List<MenuItem> items = createItems();

    if(target != null) {
      target.removeAll(currentItems);
    }

    currentItems = items;

    if(target != null) {
      target.addAll(anchorIndex(), items);
    }

    syncedDomain = model.getDomain();
    syncedApplicable = model.isApplicable();

    updateSeparator();
  }

  private List<MenuItem> createItems() {
    detachRadios();

    List<MenuItem> items = new ArrayList<>();

    if(!model.isApplicable()) {
      return items;
    }

    IndexedView<T> view = indexedView();

    if(view == null) {
      return items;
    }

    long size = view.size();
    int count = (int)Math.min(limit, size);
    T selected = model.getValue();
    List<T> options = new ArrayList<>(count);

    for(int i = 0; i < count; i++) {
      options.add(view.get(i));
    }

    long selectedIndex = view.indexOf(selected);

    if(selectedIndex >= count && count > 0) {
      options.set(count - 1, view.get(selectedIndex));
    }

    updating = true;

    try {
      for(T value : options) {
        RadioMenuItem radio = new RadioMenuItem(label.apply(value));

        radio.getStyleClass().addAll(styleClasses);
        radio.setToggleGroup(toggleGroup);
        radio.setSelected(Objects.equals(value, selected));
        radio.selectedProperty().subscribe((observable, isSelected) -> {
          if(isSelected && !updating) {
            model.setValue(value);
          }
        });

        radios.add(radio);
        values.add(value);
        items.add(radio);
      }
    }
    finally {
      updating = false;
    }

    if(size > limit) {
      MenuItem overflow = new MenuItem("... " + (size - limit) + " more");

      overflow.setDisable(true);
      items.add(overflow);
    }

    return items;
  }

  private void detachRadios() {
    for(RadioMenuItem radio : radios) {
      radio.setToggleGroup(null);
    }

    radios.clear();
    values.clear();
  }

  private int anchorIndex() {
    if(installedSeparator == null || target == null) {
      return 0;
    }

    int index = target.indexOf(installedSeparator);

    return index < 0 ? 0 : index + 1;
  }

  private void updateSeparator() {
    if(installedSeparator != null && target != null) {
      installedSeparator.setVisible(
        model.isApplicable() && !currentItems.isEmpty() && hasVisibleItemsBefore(installedSeparator)
      );
    }
  }

  private boolean hasVisibleItemsBefore(MenuItem item) {
    int index = target.indexOf(item);

    for(int i = 0; i < index; i++) {
      if(target.get(i).isVisible()) {
        return true;
      }
    }

    return false;
  }

  @SuppressWarnings("unchecked")
  private IndexedView<T> indexedView() {
    View<T> view = model.getDomain().view(IndexedView.class);

    return view instanceof IndexedView<?> indexed ? (IndexedView<T>)indexed : null;
  }
}
