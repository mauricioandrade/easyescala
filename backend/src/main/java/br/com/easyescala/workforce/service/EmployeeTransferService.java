package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Actor;
import br.com.easyescala.workforce.data.DepartmentAssignment;
import br.com.easyescala.workforce.data.DepartmentAssignment.Placement;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeTransferService {

    private final DepartmentAssignmentRepository assignments;
    private final EmployeeRepository employees;
    private final EmployeeCollaborators collaborators;
    private final Clock clock;

    EmployeeTransferService(DepartmentAssignmentRepository assignments, EmployeeRepository employees,
            EmployeeCollaborators collaborators, Clock clock) {
        this.assignments = assignments;
        this.employees = employees;
        this.collaborators = collaborators;
        this.clock = clock;
    }

    @Transactional
    public EmployeeDetails transfer(AccessScope scope, UUID employeeId, Transfer transfer) {
        var scoped = writable(scope, employeeId, transfer.expectedVersion());
        collaborators.departments().findActive(scope.requireCompanyId(), transfer.departmentId())
                .filter(department -> scope.canAccessDepartment(department.id()))
                .orElseThrow(NotFoundException::new);
        var timeline = scoped.timeline();
        TransferRules.ensureAllowed(timeline, transfer);
        var actor = actor(scope);
        var current = timeline.currentPosting();
        if (TransferRules.replacesCurrent(timeline, transfer.startDate())) {
            cancel(current, actor);
        }
        assignments.save(new DepartmentAssignment(scoped.employee(),
                new Placement(transfer.departmentId(), transfer.startDate()), actor));
        record(scoped, "employee.transferred", Map.of("fromDepartmentId", current.departmentId().toString(),
                "toDepartmentId", transfer.departmentId().toString(), "startDate", transfer.startDate().toString()));
        return detail(scope, employeeId);
    }

    @Transactional
    public EmployeeDetails cancelPending(AccessScope scope, UUID employeeId, long expectedVersion) {
        var scoped = writable(scope, employeeId, expectedVersion);
        var pending = scoped.timeline().pendingPosting().orElseThrow(NotFoundException::new);
        cancel(pending, actor(scope));
        record(scoped, "employee.transfer-cancelled", Map.of("departmentId", pending.departmentId().toString(),
                "startDate", pending.startDate().toString()));
        return detail(scope, employeeId);
    }

    private ScopedEmployee writable(AccessScope scope, UUID employeeId, long expectedVersion) {
        var scoped = collaborators.timelines().requireWritable(scope, employeeId);
        collaborators.versions().requireVersion(scoped.employee(), expectedVersion);
        return scoped;
    }

    private void cancel(Posting posting, Actor actor) {
        assignments.findById(posting.id()).orElseThrow().cancel(actor);
    }

    private void record(ScopedEmployee scoped, String type, Map<String, Object> payload) {
        var employee = scoped.employee();
        collaborators.versions().increment(employee);
        assignments.flush();
        employees.flush();
        collaborators.auditLog().record(AuditEntry.of(type, employee.getId(), payload)
                .forCompany(employee.getCompanyId()));
    }

    private EmployeeDetails detail(AccessScope scope, UUID employeeId) {
        return collaborators.assembler().assemble(scope, collaborators.timelines().requireReadable(scope, employeeId));
    }

    private Actor actor(AccessScope scope) {
        return new Actor(scope.userId(), clock.instant());
    }
}
