package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.RuleCode;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DailyHoursRuleTest {

    private final DailyHoursRule rule = new DailyHoursRule();

    @ParameterizedTest(name = "{0}-{1}, 12x36: {2} -> {3} aviso")
    @CsvSource({"06:00, 17:00, false, 0", "06:00, 17:01, false, 1", "19:00, 07:00, false, 1", "19:00, 07:00, true, 0",
        "19:00, 08:00, true, 0", "19:00, 08:01, true, 1", "07:00, 07:00, false, 1"})
    void shouldWarnOnlyAboveTheDailyLimit(String start, String end, boolean twelveByThirtySix, int warnings) {
        var context = ContextBuilder.of(work(ANA, "2027-02-10", start, end));
        if (twelveByThirtySix) {
            context.twelveByThirtySix(ANA);
        }

        assertThat(rule.check(context.build())).hasSize(warnings);
    }

    @Test
    void shouldJoinDaysWithTheSameHoursInOneViolation() {
        var context = ContextBuilder.of(work(ANA, "2027-02-10", "07:00", "07:00"),
                work(ANA, "2027-02-13", "07:00", "07:00")).build();

        var violations = rule.check(context);

        assertThat(violations).singleElement().satisfies(violation -> {
            assertThat(violation.code()).isEqualTo(RuleCode.DAILY_HOURS);
            assertThat(violation.dates()).containsExactly(LocalDate.parse("2027-02-10"), LocalDate.parse("2027-02-13"));
            assertThat(violation.facts()).containsEntry("excessMinutes", 13 * 60L);
        });
    }

    @Test
    void shouldIgnoreDaysBeforeTheMonth() {
        var context = ContextBuilder.of(work(ANA, "2027-01-31", "07:00", "07:00")).build();

        assertThat(rule.check(context)).isEmpty();
    }
}
