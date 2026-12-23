package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.PositionOverride;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Patterns assigned to an employee, by the admin or a manager of their department.
 */
public interface AssignPatternUseCase {

    /**
     * Every assignment of the employee, the most recent first.
     */
    List<PatternAssignment> history(AccessScope scope, UUID employeeId);

    /**
     * Assigns a pattern from a date on. The assignment in force on the day before ends there; those that would only
     * start on or after that date are replaced.
     */
    PatternAssignment assign(AccessScope scope, NewAssignment request);

    record NewAssignment(UUID employeeId, UUID patternId, LocalDate anchor, LocalDate validFrom,
            List<PositionOverride> overrides) {
    }
}
