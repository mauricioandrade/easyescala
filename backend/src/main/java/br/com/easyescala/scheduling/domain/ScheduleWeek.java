package br.com.easyescala.scheduling.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/**
 * A week of the schedule, which starts on the day the company chose.
 */
public record ScheduleWeek(LocalDate start) {

    public static final int DAYS = 7;

    public static ScheduleWeek of(LocalDate date, DayOfWeek weekStart) {
        return new ScheduleWeek(PlannedHours.weekStartOf(date, weekStart));
    }

    public LocalDate end() {
        return start.plusDays(DAYS - 1);
    }

    public ScheduleWeek next() {
        return new ScheduleWeek(start.plusDays(DAYS));
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end());
    }

    public List<LocalDate> dates() {
        return start.datesUntil(end().plusDays(1)).toList();
    }
}
