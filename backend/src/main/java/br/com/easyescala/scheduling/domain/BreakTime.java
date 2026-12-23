package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * The break of a work day: its length and, once placed in a café slot, its start.
 */
public record BreakTime(LocalDateTime start, Duration length) {

    public static final BreakTime NONE = new BreakTime(null, Duration.ZERO);

    public BreakTime {
        Objects.requireNonNull(length, "length is required");
    }

    public boolean isPlaced() {
        return start != null;
    }

    public boolean covers(LocalDateTime time) {
        return isPlaced() && !time.isBefore(start) && time.isBefore(start.plus(length));
    }
}
