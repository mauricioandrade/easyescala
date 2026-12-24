package br.com.easyescala.scheduling.domain;

import java.util.Objects;

/**
 * A day of the cycle (0-based index) that is different for one employee, such as a fixed day off.
 */
public record PositionOverride(int position, PatternPosition value) {

    public PositionOverride {
        Objects.requireNonNull(value, "value is required");
    }
}
