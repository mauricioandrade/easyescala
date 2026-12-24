package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.util.Objects;

/**
 * What a shift is: code, name, times (with an optional Sunday and holiday variant), break and café slots.
 */
public record ShiftDefinition(String code, String name, ShiftTimes regular, ShiftTimes sundayAndHoliday,
        Duration breakDuration, BreakSlots breakSlots) {

    private static final String TYPE = "invalid-shift-times";

    public ShiftDefinition {
        code = Objects.requireNonNull(code, "code is required").strip().toUpperCase();
        name = Objects.requireNonNull(name, "name is required").strip();
        Objects.requireNonNull(regular, "regular times are required");
        breakSlots = breakSlots == null ? BreakSlots.none() : breakSlots;
        if (breakDuration.isNegative() || breakDuration.compareTo(shortestLength(regular, sundayAndHoliday)) >= 0) {
            throw new ScheduleDataException(TYPE, "breakMinutes", "O intervalo precisa ser menor que o turno.");
        }
        breakSlots.requireWithin(regular);
    }

    public ShiftTimes timesOn(boolean sundayOrHoliday) {
        return sundayOrHoliday && sundayAndHoliday != null ? sundayAndHoliday : regular;
    }

    private static Duration shortestLength(ShiftTimes regular, ShiftTimes sundayAndHoliday) {
        if (sundayAndHoliday == null || regular.length().compareTo(sundayAndHoliday.length()) <= 0) {
            return regular.length();
        }
        return sundayAndHoliday.length();
    }
}
