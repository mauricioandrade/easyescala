package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Actor;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.data.EmploymentRepository;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class EmployeeCommands {

    private final EmployeeCollaborators collaborators;
    private final EmployeeRepository employees;
    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final Clock clock;

    EmployeeCommands(EmployeeCollaborators collaborators, EmployeeRepository employees,
            EmploymentRepository employments, DepartmentAssignmentRepository assignments, Clock clock) {
        this.collaborators = collaborators;
        this.employees = employees;
        this.employments = employments;
        this.assignments = assignments;
        this.clock = clock;
    }

    ScopedEmployee writable(AccessScope scope, UUID employeeId, long expectedVersion) {
        var scoped = collaborators.timelines().requireWritable(scope, employeeId);
        collaborators.versions().requireVersion(scoped.employee(), expectedVersion);
        return scoped;
    }

    void requireWritableDepartment(AccessScope scope, UUID departmentId) {
        collaborators.departments().findActive(scope.requireCompanyId(), departmentId)
                .filter(department -> scope.canAccessDepartment(department.id()))
                .orElseThrow(NotFoundException::new);
    }

    void record(ScopedEmployee scoped, String type, Map<String, Object> payload) {
        var employee = scoped.employee();
        collaborators.versions().increment(employee);
        employments.flush();
        assignments.flush();
        employees.flush();
        collaborators.auditLog().record(AuditEntry.of(type, employee.getId(), payload)
                .forCompany(employee.getCompanyId()));
    }

    EmployeeDetails detail(AccessScope scope, UUID employeeId) {
        return collaborators.assembler().assemble(scope, collaborators.timelines().requireReadable(scope, employeeId));
    }

    Actor actor(AccessScope scope) {
        return new Actor(scope.userId(), clock.instant());
    }
}
