package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

/**
 * A worked period with its real start and end, in America/Sao_Paulo local time.
 */
public record WorkSegment(LocalDateTime start, LocalDateTime end) {

    public WorkSegment {
        Objects.requireNonNull(start, "start is required");
        Objects.requireNonNull(end, "end is required");
        if (!end.isAfter(start)) {
            throw new ScheduleDataException("invalid-shift-times", "end",
                    "O fim do período precisa ser depois do início.");
        }
    }

    public Duration length() {
        return Duration.between(start, end);
    }

    /**
     * When the time of day happens strictly inside the period, if it does.
     */
    public Optional<LocalDateTime> momentOf(LocalTime time) {
        var sameDay = start.toLocalDate().atTime(time);
        var moment = sameDay.isAfter(start) ? sameDay : sameDay.plusDays(1);
        return moment.isBefore(end) ? Optional.of(moment) : Optional.empty();
    }

    public Duration overlapWith(LocalDateTime from, LocalDateTime to) {
        var overlapStart = start.isAfter(from) ? start : from;
        var overlapEnd = end.isBefore(to) ? end : to;
        return overlapEnd.isAfter(overlapStart) ? Duration.between(overlapStart, overlapEnd) : Duration.ZERO;
    }
}
