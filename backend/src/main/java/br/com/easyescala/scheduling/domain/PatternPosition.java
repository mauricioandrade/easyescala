package br.com.easyescala.scheduling.domain;

import java.util.UUID;

/**
 * A day of a pattern cycle: a shift, or rest when the shift is null.
 */
public record PatternPosition(UUID shiftId) {

    public static PatternPosition rest() {
        return new PatternPosition(null);
    }

    public boolean isRest() {
        return shiftId == null;
    }
}
