package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.day;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.RuleCode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MonthlyAverageRuleTest {

    private final MonthlyAverageRule rule = new MonthlyAverageRule();

    @ParameterizedTest(name = "12x36 em {0}: {2} plantões, excedente {3} min")
    @CsvSource({
        "2027-01, 2027-01-01, 16, 360",
        "2027-01, 2027-01-02, 15, 0",
        "2027-02, 2027-02-01, 14, 0",
        "2027-04, 2027-04-01, 15, 0",
        "2028-01, 2028-01-01, 16, 892",
        "2028-04, 2028-04-01, 15, 515",
        "2028-02, 2028-02-01, 15, 858",
        "2026-12, 2026-12-01, 16, 103"})
    void shouldShowExcessOfTheMonthWhenTwelveByThirtySix(String month, String from, int shifts, long excess) {
        var context = ContextBuilder.of(everyOtherDay(from, shifts)).month(month).build();

        var violations = rule.check(context);

        assertThat(violations).hasSize(excess == 0 ? 0 : 1).allSatisfy(violation -> {
            assertThat(violation.code()).isEqualTo(RuleCode.MONTHLY_AVERAGE);
            assertThat(violation.facts()).containsEntry("excessMinutes", excess);
        });
    }

    @Test
    void shouldIgnoreHoursOfThePreviousMonthAndReportAverage() {
        var days = IntStream.range(-6, 31).mapToObj(LocalDate.parse("2027-01-01")::plusDays)
                .map(date -> work(ANA, date.toString(), "06:00", "13:12")).toList();

        var facts = rule.check(ContextBuilder.of(days).month("2027-01").build()).getFirst().facts();

        assertThat(facts).containsEntry("workedMinutes", 31 * 372L).containsEntry("limitMinutes", 11160L)
                .containsEntry("averageWeeklyMinutes", 7 * 372L).containsEntry("weeklyLimitMinutes", 2520L);
    }

    private static List<DayAssignment> everyOtherDay(String from, int shifts) {
        return IntStream.range(0, shifts).mapToObj(index -> LocalDate.parse(from).plusDays(2L * index))
                .map(date -> work(day(ANA, date.toString()), "07:00", "19:00")).toList();
    }
}
