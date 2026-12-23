package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AssignmentRepositoryPort {

    /**
     * Every assignment of the employees, the most recent first.
     */
    List<PatternAssignment> findByEmployees(UUID companyId, Collection<UUID> employeeIds);

    /**
     * Removes the assignments that start on or after the date and ends the one in force on the day before it.
     */
    void endBefore(EmployeeRef employee, LocalDate date);

    /**
     * Stores a new assignment, recording the user of the scope as its author.
     */
    void add(AccessScope scope, PatternAssignment assignment);

    record EmployeeRef(UUID companyId, UUID employeeId) {
    }
}
