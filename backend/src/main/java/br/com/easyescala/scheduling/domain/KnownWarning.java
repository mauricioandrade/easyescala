package br.com.easyescala.scheduling.domain;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A recurring legal warning the company decided to accept, for a rule and some employees.
 */
public record KnownWarning(UUID id, RuleCode code, Set<UUID> employeeIds) {

    public KnownWarning {
        Objects.requireNonNull(code, "code is required");
        employeeIds = Set.copyOf(employeeIds);
    }

    public boolean covers(Violation violation) {
        return violation.code() == code && violation.severity() == Severity.LEGAL_WARNING
                && violation.employeeId() != null && employeeIds.contains(violation.employeeId());
    }
}
