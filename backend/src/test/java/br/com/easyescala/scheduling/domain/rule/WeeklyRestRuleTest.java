package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.days;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeeklyRestRuleTest {

    private final WeeklyRestRule rule = new WeeklyRestRule();

    @ParameterizedTest(name = "{0}, semana desde {1}: {3} a partir de {2} = {4} avisos")
    @CsvSource({
        "2027-02, MONDAY, 2027-02-08, MMMMM--, 0",
        "2027-02, MONDAY, 2027-02-08, MMMMMM-, 1",
        "2027-02, SATURDAY, 2027-02-08, MMMMMM-, 0",
        "2027-02, SATURDAY, 2027-02-06, MMMMMM-, 1",
        "2027-05, MONDAY, 2027-04-26, MMMMMM-, 1",
        "2027-05, MONDAY, 2027-05-31, M, 0",
        "2027-04, MONDAY, 2027-04-26, MMMMM, 0",
        "2027-07, MONDAY, 2027-07-26, MMMMMM-, 1",
        "2027-08, MONDAY, 2027-07-26, MMMMMM-, 0",
        "2026-12, MONDAY, 2026-12-07, MMMMMM-, 0",
        "2026-12, MONDAY, 2026-12-07, MMMMMMM, 1",
        "2026-12, WEDNESDAY, 2026-12-09, MMMMMM-, 0",
        "2026-12, WEDNESDAY, 2026-12-16, MMMMMM-, 1",
        "2026-12, MONDAY, 2026-12-14, MMMMMM-, 1",
        "2027-12, MONDAY, 2027-12-13, MMMMM--, 0",
        "2027-12, MONDAY, 2027-12-13, MMMMMM-, 1"})
    void shouldWarnWhenWeekHasFewerRestDaysThanTheLawOfTheDate(String month, DayOfWeek weekStart, String from,
            String pattern, int expected) {
        var context = ContextBuilder.of(days(ANA, from, pattern)).month(month).weekStart(weekStart).build();

        assertThat(rule.check(context)).hasSize(expected)
                .allSatisfy(violation -> assertThat(violation.code()).isEqualTo(RuleCode.WEEKLY_REST));
    }

    @Test
    void shouldReportWeekAndRestDays() {
        var context = ContextBuilder.of(days(ANA, "2027-02-06", "MMMMMM-")).weekStart(DayOfWeek.SATURDAY).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation).extracting(Violation::employeeId).isEqualTo(ANA);
        assertThat(violation.dates()).hasSize(6).startsWith(LocalDate.parse("2027-02-06"));
        assertThat(violation.facts()).containsEntry("restDays", 1).containsEntry("requiredRestDays", 2)
                .containsEntry("weekStart", "2027-02-06").containsEntry("weekEnd", "2027-02-12");
    }
}
