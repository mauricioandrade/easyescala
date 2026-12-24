package br.com.easyescala.scheduling.domain;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class PlannedTotalsTest {

    @Test
    void shouldSumWeeksFromTheConfiguredDayIncludingThePreviousMonth() {
        var days = Stream.of("2027-01-30", "2027-01-31", "2027-02-01", "2027-02-05", "2027-02-06")
                .map(date -> work(ANA, date, "05:00", "13:00")).toList();
        var context = ContextBuilder.of(days).weekStart(DayOfWeek.SATURDAY).build();

        var totals = PlannedTotals.of(context, days);

        assertThat(totals.weeks().getFirst().start()).isEqualTo(LocalDate.parse("2027-01-30"));
        assertThat(totals.weeks().getFirst().worked()).isEqualTo(Duration.ofHours(28));
        assertThat(totals.month()).isEqualTo(Duration.ofHours(21));
    }

    @Test
    void shouldCountWholeTwentyFourHourShiftOnTheDayItStarts() {
        var wholeDay = work(ANA, "2027-02-10", "07:00", "07:00");
        var context = ContextBuilder.of(wholeDay).build();

        var totals = PlannedTotals.of(context, context.days());

        assertThat(totals.month()).isEqualTo(Duration.ofHours(23));
        assertThat(totals.night()).isEqualTo(Duration.ofHours(8));
    }

    @Test
    void shouldCountNightInReducedHours() {
        var night = work(ANA, "2027-02-10", "22:00", "05:00");
        var context = ContextBuilder.of(night).build();

        var totals = PlannedTotals.of(context, context.days());

        assertThat(totals.night()).isEqualTo(Duration.ofHours(8));
    }
}
