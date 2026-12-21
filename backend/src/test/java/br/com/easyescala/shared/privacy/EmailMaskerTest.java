package br.com.easyescala.shared.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EmailMaskerTest {

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
        "maria@posto.com.br, m***@posto.com.br",
        "a@b.c, a***@b.c",
        "sem-arroba, ***",
        "@dominio.com, ***",
        "NULL, ***"
    })
    void shouldKeepFirstLetterAndDomainWhenMasking(String email, String expected) {
        var masked = EmailMasker.mask(email);

        assertThat(masked).isEqualTo(expected);
    }
}
