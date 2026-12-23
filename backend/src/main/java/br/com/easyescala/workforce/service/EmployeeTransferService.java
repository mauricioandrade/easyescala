package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Actor;
import br.com.easyescala.workforce.data.DepartmentAssignment;
import br.com.easyescala.workforce.data.DepartmentAssignment.Placement;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeTransferService {

    private final DepartmentAssignmentRepository assignments;
    private final EmployeeCommands commands;

    EmployeeTransferService(DepartmentAssignmentRepository assignments, EmployeeCommands commands) {
        this.assignments = assignments;
        this.commands = commands;
    }

    @Transactional
    public EmployeeDetails transfer(AccessScope scope, UUID employeeId, Transfer transfer) {
        var scoped = commands.writable(scope, employeeId, transfer.expectedVersion());
        commands.requireWritableDepartment(scope, transfer.departmentId());
        var timeline = scoped.timeline();
        TransferRules.ensureAllowed(timeline, transfer);
        var actor = commands.actor(scope);
        var current = timeline.currentPosting();
        if (TransferRules.replacesCurrent(timeline, transfer.startDate())) {
            cancel(current, actor);
        }
        assignments.save(new DepartmentAssignment(scoped.employee(),
                new Placement(transfer.departmentId(), transfer.startDate()), actor));
        commands.record(scoped, "employee.transferred", Map.of("fromDepartmentId", current.departmentId().toString(),
                "toDepartmentId", transfer.departmentId().toString(), "startDate", transfer.startDate().toString()));
        return commands.detail(scope, employeeId);
    }

    @Transactional
    public EmployeeDetails cancelPending(AccessScope scope, UUID employeeId, long expectedVersion) {
        var scoped = commands.writable(scope, employeeId, expectedVersion);
        var pending = scoped.timeline().pendingPosting().orElseThrow(NotFoundException::new);
        cancel(pending, commands.actor(scope));
        commands.record(scoped, "employee.transfer-cancelled", Map.of(
                "departmentId", pending.departmentId().toString(), "startDate", pending.startDate().toString()));
        return commands.detail(scope, employeeId);
    }

    private void cancel(Posting posting, Actor actor) {
        assignments.findById(posting.id()).orElseThrow().cancel(actor);
    }
}
