package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Start and end of a shift. An end at or before the start means the shift ends on the next day.
 */
public record ShiftTimes(LocalTime start, LocalTime end) {

    public ShiftTimes {
        Objects.requireNonNull(start, "start is required");
        Objects.requireNonNull(end, "end is required");
        start = start.truncatedTo(ChronoUnit.MINUTES);
        end = end.truncatedTo(ChronoUnit.MINUTES);
        if (start.equals(end)) {
            throw new ScheduleDataException("invalid-shift-times", "end",
                    "O fim do turno não pode ser igual ao início.");
        }
    }

    public boolean crossesMidnight() {
        return end.isBefore(start);
    }

    public Duration length() {
        var length = Duration.between(start, end);
        return crossesMidnight() ? length.plusDays(1) : length;
    }

    public LocalDateTime startOn(LocalDate day) {
        return day.atTime(start);
    }

    public LocalDateTime endOn(LocalDate day) {
        return startOn(day).plus(length());
    }

    public boolean containsStrictly(LocalTime time) {
        var offset = Duration.between(start, time);
        var fromStart = offset.isNegative() ? offset.plusDays(1) : offset;
        return !fromStart.isZero() && fromStart.compareTo(length()) < 0;
    }
}
