package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.support.IntegrationTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

class LaborPolicyProviderIT extends IntegrationTest {

    @Autowired
    private LaborPolicyProvider provider;

    @ParameterizedTest(name = "{0} -> {1} h")
    @CsvSource({"2026-12-15, 44.0", "2026-12-16, 42.0", "2027-12-15, 42.0", "2027-12-16, 40.0", "2040-01-01, 40.0"})
    void shouldReturnWeeklyLimitInForceWhenDateIsAroundLawChanges(LocalDate date, String expectedHours) {
        var policy = provider.forDate(date);

        assertThat(policy.weeklyHoursLimit()).isEqualByComparingTo(expectedHours);
    }

    @Test
    void shouldReturnLegalSourceWhenPolicyIsFound() {
        var policy = provider.forDate(LocalDate.parse("2026-12-16"));

        assertThat(policy.legalSource()).contains("141/2026");
        assertThat(policy.validFrom()).isEqualTo(LocalDate.parse("2026-12-16"));
        assertThat(policy.validTo()).isEqualTo(LocalDate.parse("2027-12-15"));
    }

    @Test
    void shouldFailWhenNoPolicyIsInForce() {
        var beforeConstitution = LocalDate.parse("1980-01-01");

        assertThatThrownBy(() -> provider.forDate(beforeConstitution)).isInstanceOf(IllegalStateException.class);
    }
}
