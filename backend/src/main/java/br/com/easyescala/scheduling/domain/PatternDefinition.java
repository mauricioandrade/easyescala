package br.com.easyescala.scheduling.domain;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A cycle of 1 to {@value #MAX_POSITIONS} days, each a shift or rest. Day D of an employee is
 * {@code positions[floorMod(D - anchor, size)]}.
 */
public record PatternDefinition(String name, boolean twelveByThirtySix, List<PatternPosition> positions) {

    public static final int MAX_POSITIONS = 56;

    public PatternDefinition {
        name = Objects.requireNonNull(name, "name is required").strip();
        positions = List.copyOf(positions);
        if (positions.isEmpty() || positions.size() > MAX_POSITIONS) {
            throw new ScheduleDataException("invalid-pattern-length", "positions",
                    "O ciclo precisa ter de 1 a %d dias.".formatted(MAX_POSITIONS));
        }
    }

    public int length() {
        return positions.size();
    }

    public Set<UUID> shiftIds() {
        return positions.stream().filter(position -> !position.isRest()).map(PatternPosition::shiftId)
                .collect(Collectors.toSet());
    }
}
