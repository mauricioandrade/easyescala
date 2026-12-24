package br.com.easyescala.scheduling.domain.holiday;

import java.time.LocalDate;
import java.util.Objects;

/**
 * What the company informed about an employee before using the system: holiday days off owed and holidays worked
 * in the year. Schedules count from this date on, inclusive.
 */
public record HolidayOpening(LocalDate asOf, int owedDays, int holidaysWorkedInYear) {

    public static final HolidayOpening NONE = new HolidayOpening(LocalDate.EPOCH, 0, 0);

    public HolidayOpening {
        Objects.requireNonNull(asOf, "asOf is required");
    }
}
