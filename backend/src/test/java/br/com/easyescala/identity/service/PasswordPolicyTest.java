package br.com.easyescala.identity.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.error.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;

class PasswordPolicyTest {

    private static final PasswordPolicy policy = new PasswordPolicy();

    @Test
    void shouldAcceptPasswordWhenItHasTenCharacters() {
        assertThatCode(() -> policy.validate("Lua-Cheia7")).doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptPasswordWhenItHasSixtyFourCharacters() {
        assertThatCode(() -> policy.validate("cavalo azul ".repeat(5) + "abcd")).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "Lua-Chei7"})
    void shouldRejectPasswordWhenShorterThanTenCharacters(String password) {
        assertWeak(password, "pelo menos 10");
    }

    @Test
    void shouldRejectPasswordWhenLongerThanSixtyFourCharacters() {
        assertWeak("a".repeat(65) , "no máximo 64");
    }

    @Test
    void shouldRejectPasswordWhenLongerThanSeventyTwoBytes() {
        assertWeak("ação-ç".repeat(10), "no máximo 64");
    }

    @ParameterizedTest
    @ValueSource(strings = {"password123", "PASSWORD123", "PassWord123", "1234567890", "qwertyuiop"})
    void shouldRejectPasswordWhenItIsCommonIgnoringCase(String password) {
        assertWeak(password, "muito comum");
    }

    private static void assertWeak(String password, String reason) {
        assertThatThrownBy(() -> policy.validate(password))
                .isInstanceOfSatisfying(BusinessException.class, error -> {
                    org.assertj.core.api.Assertions.assertThat(error.status()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
                    org.assertj.core.api.Assertions.assertThat(error.type()).isEqualTo("weak-password");
                })
                .hasMessageContaining(reason);
    }
}
