package br.com.easyescala.scheduling.domain.generator;

import br.com.easyescala.scheduling.domain.PatternAssignment;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * The days an employee may be scheduled in the department and the patterns assigned to them.
 */
public record EmployeePlan(UUID employeeId, List<LocalDate> allowedDays, List<PatternAssignment> assignments) {

    public EmployeePlan {
        allowedDays = List.copyOf(allowedDays);
        assignments = List.copyOf(assignments);
    }
}
