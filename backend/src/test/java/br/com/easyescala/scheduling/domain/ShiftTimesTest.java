package br.com.easyescala.scheduling.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShiftTimesTest {

    private static final LocalDate DAY_10 = LocalDate.parse("2027-02-10");

    @Test
    void shouldEndOnNextDayWhenShiftCrossesMidnight() {
        var night = times("22:00", "06:00");

        assertThat(night.crossesMidnight()).isTrue();
        assertThat(night.length()).isEqualTo(Duration.ofHours(8));
        assertThat(night.startOn(DAY_10)).isEqualTo(LocalDateTime.parse("2027-02-10T22:00"));
        assertThat(night.endOn(DAY_10)).isEqualTo(LocalDateTime.parse("2027-02-11T06:00"));
    }

    @Test
    void shouldLastTwentyFourHoursWhenEndEqualsStart() {
        var wholeDay = times("07:00", "07:00");

        assertThat(wholeDay.length()).isEqualTo(Duration.ofHours(24));
        assertThat(wholeDay.endOn(DAY_10)).isEqualTo(LocalDateTime.parse("2027-02-11T07:00"));
        assertThat(wholeDay.containsStrictly(LocalTime.of(3, 0))).isTrue();
        assertThat(wholeDay.containsStrictly(LocalTime.of(7, 0))).isFalse();
    }

    @Test
    void shouldUseSundayTimesWhenDayIsSundayOrHoliday() {
        var morning = definition(times("06:00", "13:00"), List.of());

        assertThat(morning.timesOn(true)).isEqualTo(times("06:00", "13:00"));
        assertThat(morning.timesOn(false)).isEqualTo(times("05:00", "13:00"));
    }

    @ParameterizedTest(name = "café {0} dentro de 22:00-06:00? {1}")
    @CsvSource({"23:00, true", "03:00, true", "22:00, false", "06:00, false", "12:00, false"})
    void shouldAcceptBreakSlotOnlyWhenItIsInsideTheShift(LocalTime slot, boolean inside) {
        assertThat(times("22:00", "06:00").containsStrictly(slot)).isEqualTo(inside);
    }

    @Test
    void shouldRefuseBreakSlotOutsideShiftOrBreakAsLongAsShift() {
        var outside = List.of(LocalTime.of(14, 0));

        assertThatThrownBy(() -> definition(null, outside)).hasFieldOrPropertyWithValue("field", "breakSlots");
        assertThatThrownBy(() -> new ShiftDefinition("M", "Manhã", times("05:00", "13:00"), times("06:00", "07:00"),
                Duration.ofHours(1), BreakSlots.none())).hasFieldOrPropertyWithValue("field", "breakMinutes");
    }

    private static ShiftDefinition definition(ShiftTimes sunday, List<LocalTime> slots) {
        return new ShiftDefinition(" m ", "Manhã", times("05:00", "13:00"), sunday, Duration.ofHours(1),
                new BreakSlots(slots));
    }

    private static ShiftTimes times(String start, String end) {
        return new ShiftTimes(LocalTime.parse(start), LocalTime.parse(end));
    }
}
