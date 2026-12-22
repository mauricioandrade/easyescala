package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeAccess;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Actor;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.Employment;
import br.com.easyescala.workforce.data.EmploymentRepository;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeDismissalService {

    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final EmployeeCommands commands;
    private final EmployeeAccess access;

    EmployeeDismissalService(EmploymentRepository employments, DepartmentAssignmentRepository assignments,
            EmployeeCommands commands, EmployeeAccess access) {
        this.employments = employments;
        this.assignments = assignments;
        this.commands = commands;
        this.access = access;
    }

    @Transactional
    public EmployeeDetails dismiss(AccessScope scope, UUID employeeId, Dismissal dismissal) {
        var scoped = commands.writable(scope, employeeId, dismissal.expectedVersion());
        var timeline = scoped.timeline();
        var date = dismissal.dismissalDate();
        EmploymentRules.ensureCanDismiss(timeline, date);
        var actor = commands.actor(scope);
        currentEmployment(scoped).dismiss(date, actor);
        timeline.pendingPosting().filter(posting -> posting.startDate().isAfter(date))
                .ifPresent(posting -> cancelPosting(posting, actor));
        commands.record(scoped, "employee.dismissed", Map.of("dismissalDate", date.toString()));
        if (date.isBefore(timeline.today())) {
            access.revoke(AccessTargets.of(scoped.employee()));
        }
        return commands.detail(scope, employeeId);
    }

    @Transactional
    public EmployeeDetails cancelDismissal(AccessScope scope, UUID employeeId, long expectedVersion) {
        var scoped = commands.writable(scope, employeeId, expectedVersion);
        var dismissal = scoped.timeline().lastEmployment().dismissalDate();
        if (dismissal == null) {
            throw new NotFoundException();
        }
        EmploymentRules.ensureCanCancelDismissal(scoped.timeline());
        currentEmployment(scoped).cancelDismissal();
        commands.record(scoped, "employee.dismissal-cancelled", Map.of("dismissalDate", dismissal.toString()));
        return commands.detail(scope, employeeId);
    }

    private Employment currentEmployment(ScopedEmployee scoped) {
        return employments.findFirstByEmployeeIdOrderByAdmissionDateDesc(scoped.employee().getId()).orElseThrow();
    }

    private void cancelPosting(Posting posting, Actor actor) {
        assignments.findById(posting.id()).orElseThrow().cancel(actor);
    }
}
