package br.com.easyescala.shared.cpf;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CpfValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "529.982.247-25", "11144477735", " 111.444.777-35 "})
    void shouldAcceptCpfWhenCheckDigitsMatch(String cpf) {
        var isValid = CpfValidator.isValid(cpf);

        assertThat(isValid).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"52998224724", "52998224715", "5299822472", "529982247250", "11111111111",
            "00000000000", "5299822472A", "529/982/247-25"})
    void shouldRejectCpfWhenFormatOrCheckDigitsAreWrong(String cpf) {
        var isValid = CpfValidator.isValid(cpf);

        assertThat(isValid).isFalse();
    }

    @Test
    void shouldKeepOnlyDigitsWhenNormalizing() {
        var normalized = CpfValidator.normalize(" 529.982.247-25 ");

        assertThat(normalized).isEqualTo("52998224725");
    }

    @Test
    void shouldReportViolationWhenAnnotatedFieldHasInvalidCpf() {
        record Person(@ValidCpf String cpf) {
        }
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();

            var invalid = validator.validate(new Person("52998224724"));
            var valid = validator.validate(new Person("52998224725"));
            var absent = validator.validate(new Person(null));

            assertThat(invalid).extracting(ConstraintViolation::getMessage).containsExactly("CPF inválido.");
            assertThat(valid).isEmpty();
            assertThat(absent).isEmpty();
        }
    }
}
