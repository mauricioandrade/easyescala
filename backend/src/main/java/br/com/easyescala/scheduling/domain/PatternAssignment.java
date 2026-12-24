package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A pattern given to an employee: the anchor is the date of position 0, and the overrides change positions of the
 * cycle only for this employee.
 */
public record PatternAssignment(UUID id, UUID employeeId, SchedulePattern pattern, LocalDate anchor,
        Validity validity, List<PositionOverride> overrides) {

    private static final String FIELD = "overrides";

    public PatternAssignment {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(employeeId, "employeeId is required");
        Objects.requireNonNull(pattern, "pattern is required");
        Objects.requireNonNull(anchor, "anchor is required");
        Objects.requireNonNull(validity, "validity is required");
        overrides = List.copyOf(overrides);
        requirePositionsWithin(pattern.definition().length(), overrides);
    }

    public PatternPosition positionOn(LocalDate date) {
        var index = Math.floorMod(ChronoUnit.DAYS.between(anchor, date), pattern.definition().length());
        return overrides.stream().filter(override -> override.position() == index).findFirst()
                .map(PositionOverride::value).orElseGet(() -> pattern.definition().positions().get(index));
    }

    public boolean isValidOn(LocalDate date) {
        return validity.contains(date);
    }

    public Set<UUID> overrideShiftIds() {
        return overrides.stream().map(PositionOverride::value).filter(value -> !value.isRest())
                .map(PatternPosition::shiftId).collect(Collectors.toSet());
    }

    private static void requirePositionsWithin(int length, List<PositionOverride> overrides) {
        if (overrides.stream().anyMatch(override -> override.position() < 0 || override.position() >= length)) {
            throw new ScheduleDataException("position-out-of-range", FIELD,
                    "O ajuste precisa ser de um dia do ciclo, que tem %d dias.".formatted(length));
        }
        var positions = new HashSet<Integer>();
        if (!overrides.stream().allMatch(override -> positions.add(override.position()))) {
            throw new ScheduleDataException("repeated-position", FIELD,
                    "Cada dia do ciclo pode ter um só ajuste.");
        }
    }
}
