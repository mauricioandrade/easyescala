package br.com.easyescala.shared.cnpj;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CnpjValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"11222333000181", "11.222.333/0001-81", "12ABC34501DE35", "12.abc.345/01de-35"})
    void shouldAcceptCnpjWhenCheckDigitsMatch(String cnpj) {
        var isValid = CnpjValidator.isValid(cnpj);

        assertThat(isValid).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"11222333000182", "12ABC34501DE36", "1122233300018", "112223330001811",
            "00000000000000", "AAAAAAAAAAAA00", "12ABC34501DEA5"})
    void shouldRejectCnpjWhenFormatOrCheckDigitsAreWrong(String cnpj) {
        var isValid = CnpjValidator.isValid(cnpj);

        assertThat(isValid).isFalse();
    }

    @Test
    void shouldRemoveMaskAndUppercaseWhenNormalizing() {
        var normalized = CnpjValidator.normalize(" 12.abc.345/01de-35 ");

        assertThat(normalized).isEqualTo("12ABC34501DE35");
    }

    @Test
    void shouldReportViolationWhenAnnotatedFieldHasInvalidCnpj() {
        record Company(@ValidCnpj String cnpj) {
        }
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();

            var invalid = validator.validate(new Company("11222333000182"));
            var valid = validator.validate(new Company("11222333000181"));
            var absent = validator.validate(new Company(null));

            assertThat(invalid).extracting(violation -> violation.getMessage()).containsExactly("CNPJ inválido.");
            assertThat(valid).isEmpty();
            assertThat(absent).isEmpty();
        }
    }
}
