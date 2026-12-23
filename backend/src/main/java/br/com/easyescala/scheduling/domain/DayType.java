package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.Set;

/**
 * Kind of day for coverage and Sunday/holiday shift times. A holiday wins over Sunday, Sunday over Saturday.
 */
public enum DayType {
    WEEKDAY,
    SATURDAY,
    SUNDAY,
    HOLIDAY;

    public static DayType of(LocalDate date, Set<LocalDate> holidays) {
        if (holidays.contains(date)) {
            return HOLIDAY;
        }
        return switch (date.getDayOfWeek()) {
            case SUNDAY -> SUNDAY;
            case SATURDAY -> SATURDAY;
            default -> WEEKDAY;
        };
    }

    public boolean isSundayOrHoliday() {
        return this == SUNDAY || this == HOLIDAY;
    }
}
