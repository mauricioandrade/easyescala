package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.IntegrationTest;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

class LaborPolicyParametersIT extends IntegrationTest {

    @Autowired
    private LaborPolicyProvider provider;

    @ParameterizedTest(name = "{0} -> {1} repousos")
    @CsvSource({"2026-12-15, 1", "2026-12-16, 2", "2027-12-16, 2"})
    void shouldRequireTwoWeeklyRestDaysFromConstitutionalAmendmentOn(LocalDate date, int expectedRestDays) {
        var rules = provider.forDate(date).rules();

        assertThat(rules.rest().minWeeklyRestDays()).isEqualTo(expectedRestDays);
    }

    @Test
    void shouldExposeRestBreakSundayAndNightParametersInForce() {
        var rules = provider.forDate(LocalDate.parse("2027-02-01")).rules();

        assertThat(rules.daily().limit()).isEqualTo(Duration.ofHours(10));
        assertThat(rules.daily().twelveByThirtySixLimit()).isEqualTo(Duration.ofHours(12));
        assertThat(rules.rest().minInterShiftRest()).isEqualTo(Duration.ofHours(11));
        assertThat(rules.rest().maxConsecutiveWorkDays()).isEqualTo(6);
        assertThat(rules.breaks().longBreakMin()).isEqualTo(Duration.ofHours(1));
        assertThat(rules.breaks().shortBreakMin()).isEqualTo(Duration.ofMinutes(15));
        assertThat(rules.sunday().maxWeeksCommerce()).isEqualTo(3);
        assertThat(rules.night().start()).isEqualTo(LocalTime.of(22, 0));
        assertThat(rules.night().end()).isEqualTo(LocalTime.of(5, 0));
        assertThat(rules.night().reducedHour()).isEqualTo(Duration.ofMinutes(52).plusSeconds(30));
        assertThat(rules.twelveByThirtySixHolidayCompensated()).isTrue();
    }

    @Test
    void shouldGiveLegalSourceOfEachRule() {
        var rules = provider.forDate(LocalDate.parse("2027-02-01")).rules();

        assertThat(rules.ruleSources()).containsEntry("INTER_SHIFT_REST", "CLT art. 66")
                .containsEntry("DAILY_HOURS", "CLT arts. 59 e 59-A")
                .containsEntry("WEEKLY_REST", "Emenda Constitucional 141/2026");
    }
}
