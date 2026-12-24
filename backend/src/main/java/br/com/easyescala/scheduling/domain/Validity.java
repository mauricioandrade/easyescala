package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * An inclusive date range that stays open while it has no end.
 */
public record Validity(LocalDate from, LocalDate to) {

    public Validity {
        Objects.requireNonNull(from, "from is required");
        if (to != null && to.isBefore(from)) {
            throw new IllegalArgumentException("Validity ends before it starts: " + from + " to " + to);
        }
    }

    public static Validity startingOn(LocalDate from) {
        return new Validity(from, null);
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(from) && (to == null || !date.isAfter(to));
    }
}
