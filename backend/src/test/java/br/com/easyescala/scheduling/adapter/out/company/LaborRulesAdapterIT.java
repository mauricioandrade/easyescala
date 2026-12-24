package br.com.easyescala.scheduling.adapter.out.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.IntegrationTest;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

class LaborRulesAdapterIT extends IntegrationTest {

    @Autowired
    private LaborRulesAdapter laborRules;

    @ParameterizedTest
    @CsvSource({"2026-12-15, 44, 1, 42, 2", "2027-12-15, 42, 2, 40, 2"})
    void shouldResolveRulesPerDateWhenLawChangesWithinThePeriod(LocalDate lastDay, int hoursBefore, int restBefore,
            int hoursAfter, int restAfter) {
        var rules = laborRules.rulesBetween(lastDay.minusDays(14), lastDay.plusDays(16));

        var before = rules.get(lastDay);
        var after = rules.get(lastDay.plusDays(1));
        assertThat(rules).hasSize(31);
        assertThat(before.weeklyLimit()).isEqualTo(Duration.ofHours(hoursBefore));
        assertThat(before.rest().minWeeklyRestDays()).isEqualTo(restBefore);
        assertThat(after.weeklyLimit()).isEqualTo(Duration.ofHours(hoursAfter));
        assertThat(after.rest().minWeeklyRestDays()).isEqualTo(restAfter);
    }
}
