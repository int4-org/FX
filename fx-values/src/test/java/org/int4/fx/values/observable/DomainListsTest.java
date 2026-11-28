package org.int4.fx.values.observable;

import javafx.collections.ObservableList;

import org.int4.fx.values.domain.Domain;
import org.int4.fx.values.domain.DomainSource;
import org.int4.fx.values.domain.ListEditor;
import org.int4.fx.values.model.ChoiceModel;
import org.int4.fx.values.model.MultiChoiceModel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainListsTest {

  @Test
  void observableShouldShowDomainItems() {
    ObservableList<String> items = DomainLists.observable(Domain.of("a", "b"));

    assertThat(items).containsExactly("a", "b");
  }

  @Test
  void observableShouldShowAnEmptyListForDomainsWithoutAnIndexedView() {
    ObservableList<String> items = DomainLists.observable(Domain.<String>where(v -> true));

    assertThat(items).isEmpty();
  }

  @Test
  void observableShouldFollowAnEditor() {
    ListEditor<String> editor = Domain.of("a", "b").editor();
    ObservableList<String> items = DomainLists.observable(editor);

    editor.add("c");

    assertThat(items).containsExactly("a", "b", "c");

    editor.set(0, "x");

    assertThat(items).containsExactly("x", "b", "c");

    editor.remove(1);

    assertThat(items).containsExactly("x", "c");
  }

  @Test
  void observableShouldFollowAModel() {
    ChoiceModel<String> model = ChoiceModel.of("A", Domain.of("A", "B"));
    ObservableList<String> items = DomainLists.observable(model);

    assertThat(items).containsExactly("A", "B");

    model.setDomain(Domain.of("B", "C"));

    assertThat(items).containsExactly("B", "C");
  }

  @Test
  void observableShouldFollowAMultiChoiceModelEditor() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(Domain.any());
    ObservableList<String> items = DomainLists.observable(model.editor());

    model.editor().add("a");
    model.editor().add("b");

    assertThat(items).containsExactly("a", "b");

    model.editor().set(0, "x");

    assertThat(items).containsExactly("x", "b");

    model.editor().remove(1);

    assertThat(items).containsExactly("x");

    model.setValue(java.util.List.of("c", "d"));

    assertThat(items).containsExactly("c", "d");
  }

  @Test
  void observableShouldBeReadOnly() {
    ObservableList<String> items = DomainLists.observable(Domain.of("a"));

    assertThatThrownBy(() -> items.add("b")).isInstanceOf(UnsupportedOperationException.class);
    assertThatThrownBy(() -> items.set(0, "b")).isInstanceOf(UnsupportedOperationException.class);
    assertThatThrownBy(() -> items.remove(0)).isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void observableShouldRejectNullArguments() {
    assertThatThrownBy(() -> DomainLists.observable((Domain<String>)null))
      .isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> DomainLists.observable((DomainSource<String>)null))
      .isInstanceOf(NullPointerException.class);
  }
}
