package br.com.easyescala.scheduling.domain;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Company settings, shifts and the department coverage used by the rules.
 */
public record ScheduleSetup(ScheduleSettings settings, Map<UUID, Shift> shifts, DepartmentCoverage coverage) {

    public ScheduleSetup {
        shifts = Map.copyOf(shifts);
    }

    public Optional<Shift> shift(UUID shiftId) {
        return Optional.ofNullable(shifts.get(shiftId));
    }
}
