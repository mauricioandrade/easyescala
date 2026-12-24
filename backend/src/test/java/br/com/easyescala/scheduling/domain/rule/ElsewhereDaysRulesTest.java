package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.days;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.PlannedTotals;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class ElsewhereDaysRulesTest {

    @ParameterizedTest(name = "28/02 22:00-06:00, 01/03 a partir de {0}: sobrepõe? {1}")
    @CsvSource({"05:00, true", "06:00, false"})
    void shouldBlockOverlapWithTheFirstDayOfTheNextMonth(String next, boolean overlaps) {
        var context = ContextBuilder.of(work(ANA, "2027-02-28", "22:00", "06:00"))
                .elsewhere(List.of(), work(ANA, "2027-03-01", next, "13:00")).build();

        var violations = new OverlapRule().check(context);

        assertThat(violations).hasSize(overlaps ? 1 : 0).allSatisfy(violation -> assertThat(violation.dates())
                .containsExactly(LocalDate.parse("2027-02-28"), LocalDate.parse("2027-03-01")));
    }

    @Test
    void shouldBlockOverlapOnTheDayOfTheTransfer() {
        var context = ContextBuilder.of(work(ANA, "2027-02-09", "22:00", "06:00"))
                .elsewhere(List.of(work(ANA, "2027-02-10", "05:00", "13:00"))).build();

        assertThat(new OverlapRule().check(context)).hasSize(1);
    }

    @Test
    void shouldCountDaysInARowAcrossDepartments() {
        var context = transferredOnTheTenth();

        var violations = new ConsecutiveWorkDaysRule().check(context);

        assertThat(violations).singleElement()
                .satisfies(violation -> assertThat(violation.facts()).containsEntry("workDays", 8));
    }

    @ParameterizedTest
    @MethodSource("rules")
    void shouldIgnoreProblemsThatAreOnlyInTheOtherDepartment(ScheduleRule rule) {
        var context = ContextBuilder.of(days(ANA, "2027-02-22", "-------"))
                .elsewhere(days(ANA, "2027-02-01", "MMMMMMMMMMMMMMMMMMMMM")).holiday("2027-02-09").build();

        assertThat(rule.check(context)).isEmpty();
    }

    @Test
    void shouldAddHoursOfTheOtherDepartmentToTheWeekButNotToTheMonth() {
        var context = transferredOnTheTenth();

        var totals = PlannedTotals.of(context, context.daysByEmployee().get(ANA));

        assertThat(totals.month()).isEqualTo(Duration.ofHours(24));
        assertThat(totals.weeks().get(1).worked()).isEqualTo(Duration.ofHours(36));
    }

    private static ScheduleContext transferredOnTheTenth() {
        return ContextBuilder.of(days(ANA, "2027-02-10", "MMMM"))
                .elsewhere(days(ANA, "2027-02-06", "MMMM")).build();
    }

    private static Stream<ScheduleRule> rules() {
        return Stream.of(new ConsecutiveWorkDaysRule(), new WeeklyRestRule(), new WeeklyHoursRule(),
                new MonthlyAverageRule(), new SundayOffRule(), new HolidayCompensationRule());
    }
}
