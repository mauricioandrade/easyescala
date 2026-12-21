package br.com.easyescala.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TokenGeneratorTest {

    private static final int BASE64URL_LENGTH_OF_32_BYTES = 43;

    private final TokenGenerator generator = new TokenGenerator();

    @Test
    void shouldGenerateUrlSafeTokenWithMatchingHashWhenIssuing() {
        var token = generator.generate();

        assertThat(token.raw()).hasSize(BASE64URL_LENGTH_OF_32_BYTES).matches("[A-Za-z0-9_-]+");
        assertThat(token.hash()).hasSize(64).matches("[0-9a-f]+").isEqualTo(TokenGenerator.hash(token.raw()));
    }

    @Test
    void shouldGenerateDifferentTokensWhenIssuingTwice() {
        var first = generator.generate();

        var second = generator.generate();

        assertThat(first.raw()).isNotEqualTo(second.raw());
    }

    @Test
    void shouldProduceKnownSha256WhenHashing() {
        var hash = TokenGenerator.hash("abc");

        assertThat(hash).isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }
}
