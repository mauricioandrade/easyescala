package br.com.easyescala.scheduling.domain.holiday;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.off;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance.Entry;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance.EntryType;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HolidayBalanceTest {

    private static final LocalDate HOLIDAY = LocalDate.parse("2027-04-21");
    private static final LocalDate DAY_OFF = LocalDate.parse("2027-04-23");
    private static final DayAssignment WORKED_HOLIDAY = work(ANA, "2027-04-21", "06:00", "13:00");
    private static final DayAssignment HOLIDAY_OFF = off(ANA, "2027-04-23", DayKind.HOLIDAY_OFF);

    @Test
    void shouldAddWorkedHolidaysAndSubtractDaysOffFromTheOpening() {
        var opening = new HolidayOpening(LocalDate.parse("2027-01-01"), 2, 1);

        var balance = HolidayBalance.calculate(opening, record(HOLIDAY_OFF, WORKED_HOLIDAY));

        assertThat(balance.owedDays()).isEqualTo(2);
        assertThat(balance.workedIn(2027)).isEqualTo(2);
        assertThat(balance.entries()).containsExactly(new Entry(HOLIDAY, EntryType.HOLIDAY_WORKED),
                new Entry(DAY_OFF, EntryType.DAY_OFF));
    }

    @Test
    void shouldOweOneDayOffWhenHolidayIsWorkedWithoutOpening() {
        var balance = HolidayBalance.calculate(HolidayOpening.NONE, record(WORKED_HOLIDAY));

        assertThat(balance.owedDays()).isEqualTo(1);
        assertThat(balance.workedIn(2026)).isZero();
    }

    @Test
    void shouldIgnoreCommonWorkDaysAndHolidaysOnARestDay() {
        var commonDay = work(ANA, "2027-04-22", "06:00", "13:00");
        var holidayResting = off(ANA, "2027-04-21", DayKind.REST);

        var balance = HolidayBalance.calculate(HolidayOpening.NONE, record(commonDay, holidayResting));

        assertThat(balance.entries()).isEmpty();
    }

    @Test
    void shouldIgnoreHolidayAlreadyCompensatedByTwelveByThirtySix() {
        var history = new HolidayRecord(List.of(WORKED_HOLIDAY), Set.of(HOLIDAY), Set.of(HOLIDAY));

        assertThat(HolidayBalance.calculate(HolidayOpening.NONE, history).owedDays()).isZero();
    }

    @Test
    void shouldCountOnlyFromTheOpeningDateOn() {
        var afterHoliday = new HolidayOpening(HOLIDAY.plusDays(1), 3, 4);
        var onHoliday = new HolidayOpening(HOLIDAY, 3, 4);

        assertThat(HolidayBalance.calculate(afterHoliday, record(WORKED_HOLIDAY)).owedDays()).isEqualTo(3);
        assertThat(HolidayBalance.calculate(onHoliday, record(WORKED_HOLIDAY)).owedDays()).isEqualTo(4);
    }

    private static HolidayRecord record(DayAssignment... days) {
        return new HolidayRecord(List.of(days), Set.of(HOLIDAY), Set.of());
    }
}
