package br.com.easyescala.scheduling.domain;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlannedHoursTest {

    private static final EffectiveRules.Night NIGHT = ScheduleFixtures.rules2027().night();

    @ParameterizedTest(name = "{0}-{1} trabalha {2} min e {3} min noturnos")
    @CsvSource({"06:00, 13:00, 360, 0", "22:00, 05:00, 360, 420", "21:00, 06:00, 480, 420", "05:00, 13:00, 420, 0",
        "04:00, 12:00, 420, 60"})
    void shouldComputeWorkedAndNightMinutesWhenShiftMayCrossMidnight(String start, String end, long worked,
            long night) {
        var day = work(ANA, "2027-02-10", start, end);

        assertThat(PlannedHours.worked(day)).isEqualTo(Duration.ofMinutes(worked));
        assertThat(PlannedHours.night(day, NIGHT)).isEqualTo(Duration.ofMinutes(night));
    }

    @Test
    void shouldCountSevenClockNightHoursAsEightReducedHours() {
        var reduced = PlannedHours.reducedNight(Duration.ofHours(7), NIGHT);

        assertThat(reduced).isEqualTo(Duration.ofHours(8));
    }

    @Test
    void shouldBelongToStartDayWhenShiftCrossesMidnight() {
        var day = work(ANA, "2027-02-10", "22:00", "06:00");

        assertThat(day.date()).isEqualTo(LocalDate.parse("2027-02-10"));
        assertThat(day.segments().getFirst().end().toLocalDate()).isEqualTo(LocalDate.parse("2027-02-11"));
    }

    @Test
    void shouldSumWorkedHoursAndFindWeekStartWhenWeekStartsOnSaturday() {
        var days = List.of(work(ANA, "2027-02-10", "06:00", "13:00"), work(ANA, "2027-02-11", "06:00", "13:00"),
                ScheduleFixtures.off(ANA, "2027-02-12", DayKind.REST));

        var total = PlannedHours.worked(days);
        var weekStart = PlannedHours.weekStartOf(LocalDate.parse("2027-02-10"), DayOfWeek.SATURDAY);

        assertThat(total).isEqualTo(Duration.ofHours(12));
        assertThat(weekStart).isEqualTo(LocalDate.parse("2027-02-06"));
    }
}
