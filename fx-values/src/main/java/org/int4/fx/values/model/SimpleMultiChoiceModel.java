package org.int4.fx.values.model;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import javafx.beans.value.ObservableValue;

import org.int4.common.collection.Immutable;
import org.int4.fx.core.util.RawValue;
import org.int4.fx.core.util.Template;
import org.int4.fx.core.util.UpdatableValue;
import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.DomainSources;
import org.int4.fx.values.domain.IndexedView;
import org.int4.fx.values.domain.ListDomain;
import org.int4.fx.values.domain.ListEditor;

class SimpleMultiChoiceModel<T> extends WritableModelBase<List<T>> implements MultiChoiceModel<T> {
  private final UpdatableValue<Domain<List<T>>> compositeDomain;
  private final UpdatableValue<Domain<T>> elementDomain;
  private final ListEditor<T> editor;

  private boolean suppressEditorSync;

  SimpleMultiChoiceModel(List<T> initialValue, Domain<List<T>> compositeDomain, Domain<T> elementDomain) {
    this(createInitial(initialValue), compositeDomain, elementDomain);
  }

  private SimpleMultiChoiceModel(Initial<T> initial, Domain<List<T>> compositeDomain, Domain<T> elementDomain) {
    super(
      initial.items(),
      DomainSources.of(CompositeDomains.effective(
        Objects.requireNonNull(compositeDomain, "compositeDomain"),
        Objects.requireNonNull(elementDomain, "elementDomain")
      ))
    );

    this.compositeDomain = UpdatableValue.of(compositeDomain);
    this.elementDomain = UpdatableValue.of(elementDomain);
    this.editor = initial.editor();

    editor.transitions(this::onEditorTransition);
  }

  private record Initial<T>(List<T> items, ListEditor<T> editor) {
  }

  private static <T> Initial<T> createInitial(List<T> initialValue) {
    Objects.requireNonNull(initialValue, "initialValue");

    ListDomain<T> domain = ListDomain.from(initialValue);
    ListEditor<T> editor = domain.editor();
    IndexedView<T> view = domain.requireView(IndexedView.class);
    List<T> items = view.asList();

    return new Initial<>(items, editor);
  }

  @Override
  public ListEditor<T> editor() {
    return editor;
  }

  @Override
  protected void writeValue(List<T> newValue) {
    applyItems(newValue);
  }

  @Override
  public <U> boolean trySet(U value, Function<U, List<T>> converter, Template template) {
    Objects.requireNonNull(converter, "converter");
    Objects.requireNonNull(template, "template");

    List<T> converted;

    try {
      converted = converter.apply(value);
    }
    catch(Exception e) {
      publishRawValue(RawValue.incompatible(template));

      return false;
    }

    boolean changed = !Objects.equals(editorItems(), converted) || !evaluate(converted).equals(getRawValue());

    applyItems(converted);

    return changed;
  }

  @Override
  public ObservableValue<Domain<List<T>>> compositeDomain() {
    return compositeDomain.asObservableValue();
  }

  @Override
  public void setCompositeDomain(Domain<List<T>> domain) {
    Objects.requireNonNull(domain, "domain");

    UpdatableValue.batch(() -> {
      UpdatableValue.set(compositeDomain, domain);

      updateDomain(CompositeDomains.effective(domain, elementDomain.getValue()));
    });
  }

  @Override
  public ObservableValue<Domain<T>> elementDomain() {
    return elementDomain.asObservableValue();
  }

  @Override
  public void setElementDomain(Domain<T> domain) {
    Objects.requireNonNull(domain, "domain");

    UpdatableValue.batch(() -> {
      UpdatableValue.set(elementDomain, domain);

      updateDomain(CompositeDomains.effective(compositeDomain.getValue(), domain));
    });
  }

  @Override
  protected List<T> makeImmutable(List<T> input) {
    return Immutable.of(input);
  }

  private void applyItems(List<T> items) {
    if(!Objects.equals(editorItems(), items)) {
      suppressEditorSync = true;

      try {
        editor.setAll(items == null ? List.of() : items);
      }
      finally {
        suppressEditorSync = false;
      }
    }

    RawValue<List<T>> next = evaluate(items == null ? null : editorItems());

    if(!next.equals(getRawValue())) {
      publishRawValue(next);
    }
  }

  private void onEditorTransition(DomainTransition<T> transition) {
    if(!suppressEditorSync) {
      RawValue<List<T>> next = evaluate(itemsOf(transition.successor()));

      if(!next.equals(getRawValue())) {
        publishRawValue(next);
      }
    }
  }

  private List<T> editorItems() {
    IndexedView<T> view = editor.getDomain().requireView(IndexedView.class);

    return view.asList();
  }

  private static <T> List<T> itemsOf(Domain<T> domain) {
    return switch(domain.view(IndexedView.class)) {
      case IndexedView<T> view -> view.asList();
      default -> List.of();
    };
  }
}
