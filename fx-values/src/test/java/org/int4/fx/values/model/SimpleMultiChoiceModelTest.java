package org.int4.fx.values.model;

import java.util.ArrayList;
import java.util.List;

import org.int4.fx.core.util.RawValue;
import org.int4.fx.core.util.Template;
import org.int4.fx.values.domain.Domain;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SimpleMultiChoiceModelTest {
  private static final Template INCOMPATIBLE_TEMPLATE = Template.of("test.incompatible");

  @Test
  void editorShouldExposeTheInitialItems() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A", "B"), Domain.any());

    assertThat(model.editor().size()).isEqualTo(2);
    assertThat(model.editor().get(0)).isEqualTo("A");
    assertThat(model.editor().get(1)).isEqualTo("B");
    assertThat(model.getValue()).containsExactly("A", "B");
  }

  @Test
  void editorShouldBeStable() {
    MultiChoiceModel<String> model = MultiChoiceModel.of();

    assertThat(model.editor()).isSameAs(model.editor());
  }

  @Test
  void editorEditsShouldUpdateTheValue() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(Domain.any());

    model.editor().add("A");
    assertThat(model.getValue()).containsExactly("A");

    model.editor().add(0, "B");
    assertThat(model.getValue()).containsExactly("B", "A");

    model.editor().set(1, "C");
    assertThat(model.getValue()).containsExactly("B", "C");

    model.editor().remove(0);
    assertThat(model.getValue()).containsExactly("C");
  }

  @Test
  void editorEditsShouldUpdateValidity() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of(), Domain.where(list -> list.size() <= 2), Domain.any());

    model.editor().add("A");
    model.editor().add("B");

    assertThat(model.isValid()).isTrue();

    model.editor().add("C");

    assertThat(model.isValid()).isFalse();
    assertThat(model.getValue()).isNull();
    assertThat(model.getRawValue()).isInstanceOf(RawValue.Invalid.class);

    model.editor().remove(0);

    assertThat(model.isValid()).isTrue();
    assertThat(model.getValue()).containsExactly("B", "C");
  }

  @Test
  void invalidElementsShouldMakeTheModelInvalid() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(Domain.of("A", "B"));

    model.editor().add("C");

    assertThat(model.isValid()).isFalse();
    assertThat(model.getValue()).isNull();
    assertThat(model.getRawValue()).isInstanceOf(RawValue.Invalid.class);
  }

  @Test
  void setValueShouldReplaceTheEditorItems() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any());

    model.setValue(List.of("B", "C"));

    assertThat(model.getValue()).containsExactly("B", "C");
    assertThat(model.editor().size()).isEqualTo(2);
    assertThat(model.editor().get(0)).isEqualTo("B");
    assertThat(model.editor().get(1)).isEqualTo("C");
  }

  @Test
  void setValueNullShouldClearTheEditorAndKeepANullValue() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.<List<String>>any(), Domain.any());

    model.setValue(null);

    assertThat(model.getRawValue()).isEqualTo(RawValue.valid(null));
    assertThat(model.getValue()).isNull();
    assertThat(model.editor().size()).isZero();

    model.editor().add("B");

    assertThat(model.getValue()).containsExactly("B");
  }

  @Test
  void setValueShouldMakeTheValueImmutable() {
    List<String> input = new ArrayList<>(List.of("A"));
    MultiChoiceModel<String> model = MultiChoiceModel.of(input, Domain.any());

    input.add("B");

    assertThat(model.getValue()).containsExactly("A");

    List<String> replacement = new ArrayList<>(List.of("C"));

    model.setValue(replacement);
    replacement.add("D");

    assertThat(model.getValue()).containsExactly("C");
  }

  @Test
  void trySetShouldReplaceTheEditorItems() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any());

    assertThat(model.trySet(List.of("B"), value -> value, INCOMPATIBLE_TEMPLATE)).isTrue();

    assertThat(model.getValue()).containsExactly("B");
    assertThat(model.editor().size()).isEqualTo(1);
    assertThat(model.editor().get(0)).isEqualTo("B");
    assertThat(model.trySet(List.of("B"), value -> value, INCOMPATIBLE_TEMPLATE)).isFalse();
  }

  @Test
  void trySetFailureShouldMarkTheModelIncompatibleAndLeaveTheEditorUnchanged() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any());

    assertThat(model.trySet("invalid", value -> {
      throw new IllegalArgumentException("cannot convert");
    }, INCOMPATIBLE_TEMPLATE)).isFalse();

    assertThat(model.getRawValue()).isEqualTo(RawValue.incompatible(INCOMPATIBLE_TEMPLATE));
    assertThat(model.isValid()).isFalse();
    assertThat(model.editor().size()).isEqualTo(1);
    assertThat(model.editor().get(0)).isEqualTo("A");
  }

  @Test
  void editorEditsShouldRecoverFromAnIncompatibleState() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any());

    model.trySet("invalid", value -> {
      throw new IllegalArgumentException("cannot convert");
    }, INCOMPATIBLE_TEMPLATE);

    assertThat(model.getRawValue()).isInstanceOf(RawValue.Incompatible.class);

    model.editor().add("B");

    assertThat(model.isValid()).isTrue();
    assertThat(model.getValue()).containsExactly("A", "B");
  }

  @Test
  void domainChangesShouldReevaluateTheCurrentValue() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.<List<String>>where(list -> list.size() < 2), Domain.any());

    assertThat(model.isValid()).isTrue();

    model.setCompositeDomain(Domain.where(list -> list.size() < 1));

    assertThat(model.isValid()).isFalse();

    model.setCompositeDomain(Domain.any());

    assertThat(model.isValid()).isTrue();
    assertThat(model.getValue()).containsExactly("A");
  }

  @Test
  void elementDomainChangesShouldReevaluateTheCurrentValue() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any());

    assertThat(model.isValid()).isTrue();

    model.setElementDomain(Domain.of("B"));

    assertThat(model.isValid()).isFalse();

    model.setElementDomain(Domain.any());

    assertThat(model.isValid()).isTrue();
  }

  @Test
  void inapplicableDomainShouldMakeTheModelInapplicableAndValid() {
    MultiChoiceModel<String> model = MultiChoiceModel.of(List.of("A"), Domain.any(), Domain.any());

    model.setCompositeDomain(Domain.inapplicable());

    assertThat(model.isApplicable()).isFalse();
    assertThat(model.isValid()).isTrue();
    assertThat(model.getValue()).isNull();
  }
}
