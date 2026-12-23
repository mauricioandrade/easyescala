package br.com.easyescala.scheduling.domain;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * All coverage requirements of a department, one per shift. The fingerprint changes whenever the content does,
 * and guards concurrent edits of the whole list.
 */
public record DepartmentCoverage(UUID departmentId, List<CoverageRequirement> requirements) {

    public DepartmentCoverage {
        Objects.requireNonNull(departmentId, "departmentId is required");
        requirements = requirements.stream().sorted(Comparator.comparing(item -> item.shiftId().toString())).toList();
        var shifts = new HashSet<UUID>();
        if (!requirements.stream().allMatch(item -> shifts.add(item.shiftId()))) {
            throw new ScheduleDataException("invalid-coverage", "requirements",
                    "Cada turno aparece uma só vez na cobertura.");
        }
    }

    public long fingerprint() {
        return Integer.toUnsignedLong(requirements.hashCode());
    }

    public List<UUID> shiftIds() {
        return requirements.stream().map(CoverageRequirement::shiftId).toList();
    }
}
