package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.day;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.withBreak;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.RuleCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IntraShiftBreakRuleTest {

    private final IntraShiftBreakRule rule = new IntraShiftBreakRule();

    @ParameterizedTest(name = "{0}-{1} com {2} min de intervalo = {3} avisos")
    @CsvSource({
        "05:00, 13:00, 30, 1",
        "05:00, 13:00, 59, 1",
        "05:00, 13:00, 60, 0",
        "05:00, 14:00, 120, 0",
        "05:00, 14:00, 121, 1",
        "22:00, 06:00, 30, 1",
        "06:00, 12:15, 15, 0",
        "06:00, 12:16, 15, 1",
        "06:00, 11:00, 10, 1",
        "06:00, 11:00, 15, 0",
        "06:00, 10:00, 0, 0",
        "06:00, 10:01, 0, 1"})
    void shouldWarnWhenBreakIsOutsideTheLimitsForTheHoursWorked(String start, String end, int breakMinutes,
            int expected) {
        var shift = withBreak(work(day(ANA, "2027-02-10"), start, end), breakMinutes);

        var violations = rule.check(ContextBuilder.of(shift).build());

        assertThat(violations).hasSize(expected)
                .allSatisfy(violation -> assertThat(violation.code()).isEqualTo(RuleCode.INTRA_SHIFT_BREAK));
    }

    @Test
    void shouldGroupDaysOfTheMonthWithTheSameProblem() {
        var context = ContextBuilder.of(
                withBreak(work(ANA, "2027-01-31", "05:00", "13:00"), 30),
                withBreak(work(ANA, "2027-02-01", "05:00", "13:00"), 30),
                withBreak(work(ANA, "2027-02-02", "05:00", "13:00"), 30),
                withBreak(work(ANA, "2027-02-03", "06:00", "11:00"), 10)).build();

        var violations = rule.check(context);

        assertThat(violations).extracting(violation -> violation.dates().size()).containsExactlyInAnyOrder(2, 1);
        assertThat(violations).filteredOn(violation -> violation.dates().size() == 2).singleElement()
                .satisfies(violation -> assertThat(violation.facts()).containsEntry("breakMinutes", 30L)
                        .containsEntry("minBreakMinutes", 60L).containsEntry("maxBreakMinutes", 120L));
    }
}
