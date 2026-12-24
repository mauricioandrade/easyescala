package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.off;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HolidayCompensationRuleTest {

    private static final String WEDNESDAY = "2027-02-10";
    private static final DayAssignment WORKED_HOLIDAY = work(ANA, WEDNESDAY, "06:00", "13:00");

    private final HolidayCompensationRule rule = new HolidayCompensationRule();

    @ParameterizedTest(name = "folga em {0} ({1}): {2} avisos")
    @CsvSource({
        "2027-02-12, HOLIDAY_OFF, 0",
        "2027-02-08, HOLIDAY_OFF, 0",
        "2027-02-12, REST, 1",
        "2027-02-15, HOLIDAY_OFF, 1",
        "2027-02-07, HOLIDAY_OFF, 1"})
    void shouldWarnWhenWorkedHolidayHasNoHolidayOffInTheSameWeek(String date, DayKind kind, int expected) {
        var context = ContextBuilder.of(WORKED_HOLIDAY, off(ANA, date, kind)).holiday(WEDNESDAY).build();

        assertThat(rule.check(context)).hasSize(expected).allSatisfy(violation -> {
            assertThat(violation.code()).isEqualTo(RuleCode.HOLIDAY_COMPENSATION);
            assertThat(violation.severity()).isEqualTo(Severity.LEGAL_WARNING);
            assertThat(violation.facts()).containsEntry("holiday", WEDNESDAY).containsEntry("weekEnd", "2027-02-14");
        });
    }

    @Test
    void shouldIgnoreHolidayOnADayOff() {
        var context = ContextBuilder.of(off(ANA, WEDNESDAY, DayKind.REST)).holiday(WEDNESDAY).build();

        assertThat(rule.check(context)).isEmpty();
    }

    @Test
    void shouldIgnoreWorkedHolidayWhenTwelveByThirtySixCompensatesIt() {
        var context = ContextBuilder.of(WORKED_HOLIDAY).holiday(WEDNESDAY).twelveByThirtySix(ANA).build();

        assertThat(rule.check(context)).isEmpty();
    }

    @Test
    void shouldNeedOneDayOffForEachHolidayOfTheWeek() {
        var context = ContextBuilder.of(work(ANA, "2027-02-08", "06:00", "13:00"), WORKED_HOLIDAY,
                off(ANA, "2027-02-12", DayKind.HOLIDAY_OFF)).holiday("2027-02-08").holiday(WEDNESDAY).build();

        assertThat(rule.check(context)).singleElement()
                .satisfies(violation -> assertThat(violation.dates()).containsExactly(LocalDate.parse(WEDNESDAY)));
    }
}
