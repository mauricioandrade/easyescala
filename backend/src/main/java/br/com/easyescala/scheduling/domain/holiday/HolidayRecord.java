package br.com.easyescala.scheduling.domain.holiday;

import br.com.easyescala.scheduling.domain.DayAssignment;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Scheduled days of one employee, the holidays, and the dates on which a 12x36 already compensates a holiday.
 */
public record HolidayRecord(List<DayAssignment> days, Set<LocalDate> holidays, Set<LocalDate> compensatedDates) {

    public HolidayRecord {
        days = List.copyOf(days);
        holidays = Set.copyOf(holidays);
        compensatedDates = Set.copyOf(compensatedDates);
    }

    boolean isOwed(DayAssignment day) {
        return day.isWork() && holidays.contains(day.date()) && !compensatedDates.contains(day.date());
    }
}
