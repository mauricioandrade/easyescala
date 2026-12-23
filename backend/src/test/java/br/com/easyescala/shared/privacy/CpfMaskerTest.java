package br.com.easyescala.shared.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CpfMaskerTest {

    @Test
    void shouldShowOnlyMiddleDigitsWhenCpfIsComplete() {
        var masked = CpfMasker.mask("52998224725");

        assertThat(masked).isEqualTo("***.982.247-**");
    }

    @Test
    void shouldMaskCpfWhenInputHasPunctuation() {
        var masked = CpfMasker.mask("529.982.247-25");

        assertThat(masked).isEqualTo("***.982.247-**");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"5299822472", "529982247250", "5299822472A"})
    void shouldHideEverythingWhenCpfIsMalformed(String cpf) {
        var masked = CpfMasker.mask(cpf);

        assertThat(masked).isEqualTo("***.***.***-**");
    }
}
