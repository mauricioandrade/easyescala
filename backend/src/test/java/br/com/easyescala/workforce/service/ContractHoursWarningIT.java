package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.IntegrationTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ContractHoursWarningIT extends IntegrationTest {

    private static final int MINUTES_PER_HOUR = 60;
    private static final LocalDate DEC_22_2026 = LocalDate.of(2026, 12, 22);

    @Autowired
    private ContractHoursWarnings warnings;

    @Test
    void shouldWarnWhenContractIsAboveLimitInForce() {
        var result = warnings.evaluate(43 * MINUTES_PER_HOUR, DEC_22_2026);

        assertThat(result).singleElement().satisfies(warning -> {
            assertThat(warning.code()).isEqualTo("CONTRACT_ABOVE_WEEKLY_LIMIT");
            assertThat(warning.severity()).isEqualTo("LEGAL_WARNING");
            assertThat(warning.message()).contains("43 h", "42 h", "22/12/2026");
            assertThat(warning.legalSource()).isNotBlank();
        });
    }

    @Test
    void shouldNotWarnWhenContractEqualsLimit() {
        var result = warnings.evaluate(42 * MINUTES_PER_HOUR, DEC_22_2026);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldUseLimitInForceOnFutureAdmissionDate() {
        var result = warnings.evaluate(42 * MINUTES_PER_HOUR, LocalDate.of(2028, 1, 10));

        assertThat(result).singleElement().satisfies(warning -> assertThat(warning.message()).contains("40 h"));
    }
}
