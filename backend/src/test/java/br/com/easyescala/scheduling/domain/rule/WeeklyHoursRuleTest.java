package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.RuleCode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeeklyHoursRuleTest {

    private final WeeklyHoursRule rule = new WeeklyHoursRule();

    @ParameterizedTest(name = "{0} desde {1}: {2} dias 06:00-{3} = {4} avisos")
    @CsvSource({
        "2027-02, 2027-02-08, 5, 14:00, 0",
        "2027-02, 2027-02-08, 6, 14:00, 0",
        "2027-02, 2027-02-08, 6, 14:01, 1",
        "2027-02, 2027-01-30, 6, 14:01, 0",
        "2027-05, 2027-04-26, 6, 14:01, 1",
        "2027-07, 2027-07-26, 6, 14:01, 1",
        "2027-08, 2027-07-26, 6, 14:01, 0",
        "2026-12, 2026-12-07, 5, 15:48, 0",
        "2026-12, 2026-12-07, 5, 15:49, 1",
        "2027-12, 2027-12-06, 6, 14:00, 0",
        "2027-12, 2027-12-20, 5, 15:00, 0",
        "2027-12, 2027-12-20, 6, 14:00, 1"})
    void shouldWarnWhenWeekGoesOverTheLimitOfTheLawOfTheDate(String month, String from, int count, String end,
            int expected) {
        var context = ContextBuilder.of(workDays(from, count, end)).month(month).build();

        assertThat(rule.check(context)).hasSize(expected)
                .allSatisfy(violation -> assertThat(violation.code()).isEqualTo(RuleCode.WEEKLY_HOURS));
    }

    @ParameterizedTest(name = "semana de 12 a 18/12/2026 com 5 dias até {0} = {1} avisos")
    @CsvSource({"15:37, 0", "15:38, 1"})
    void shouldUseProportionalLimitWhenLawChangesWithinTheWeek(String end, int expected) {
        var context = ContextBuilder.of(workDays("2026-12-12", 5, end)).month("2026-12")
                .weekStart(DayOfWeek.SATURDAY).build();

        assertThat(rule.check(context)).hasSize(expected);
    }

    @Test
    void shouldReportHoursLimitAndExcess() {
        var context = ContextBuilder.of(workDays("2027-02-08", 6, "15:00")).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation.legalSource()).isEqualTo("EC 141/2026");
        assertThat(violation.facts()).containsEntry("workedMinutes", 2880L).containsEntry("limitMinutes", 2520L)
                .containsEntry("excessMinutes", 360L).containsEntry("weekStart", "2027-02-08");
    }

    private static List<DayAssignment> workDays(String from, int count, String end) {
        return LocalDate.parse(from).datesUntil(LocalDate.parse(from).plusDays(count))
                .map(date -> work(ANA, date.toString(), "06:00", end)).toList();
    }
}
