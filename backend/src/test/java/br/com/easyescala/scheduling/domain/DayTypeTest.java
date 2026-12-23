package br.com.easyescala.scheduling.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DayTypeTest {

    private static final Set<LocalDate> HOLIDAYS = Set.of(LocalDate.parse("2027-12-25"));

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"2027-02-01, WEEKDAY", "2027-02-06, SATURDAY", "2027-02-07, SUNDAY", "2027-12-25, HOLIDAY"})
    void shouldClassifyDayWhenHolidayWinsOverWeekend(LocalDate date, DayType expected) {
        assertThat(DayType.of(date, HOLIDAYS)).isEqualTo(expected);
    }
}
