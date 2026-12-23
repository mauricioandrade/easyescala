package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.Actor;
import br.com.easyescala.workforce.data.DepartmentAssignment;
import br.com.easyescala.workforce.data.DepartmentAssignment.Placement;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.Employee;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.data.Employment;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private static final String ADMISSION_DATE_FIELD = "admissionDate";
    private static final String EMAIL_FIELD = "email";

    private final EmployeeRepository employees;
    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final EmployeeCollaborators collaborators;
    private final EmployeeInvitationService invitations;
    private final Clock clock;

    EmployeeService(EmployeeRepository employees, EmploymentRepository employments,
            DepartmentAssignmentRepository assignments, EmployeeCollaborators collaborators,
            EmployeeInvitationService invitations, Clock clock) {
        this.employees = employees;
        this.employments = employments;
        this.assignments = assignments;
        this.collaborators = collaborators;
        this.invitations = invitations;
        this.clock = clock;
    }

    @Transactional
    public EmployeeDetails create(AccessScope scope, NewEmployee request) {
        var companyId = scope.requireCompanyId();
        collaborators.requireWritableDepartment(scope, request.departmentId());
        collaborators.uniqueness().ensureCpfFree(scope, request.data().cpf(), null);
        collaborators.uniqueness().ensureEmailFree(companyId, request.data().email(), null);
        collaborators.limit().ensureRoomFor(companyId, new EmploymentPeriod(request.admissionDate(), null), null);
        var actor = new Actor(scope.userId(), clock.instant());
        var employee = employees.saveAndFlush(new Employee(companyId, request.data(), actor.at()));
        employments.save(new Employment(employee, request.admissionDate(), actor));
        assignments.save(new DepartmentAssignment(employee,
                new Placement(request.departmentId(), request.admissionDate()), actor));
        collaborators.auditLog().record(AuditEntry.of("employee.created", employee.getId(),
                Map.of("departmentId", request.departmentId().toString())).forCompany(companyId));
        if (request.sendInvitation()) {
            invitations.send(scope, collaborators.timelines().requireWritable(scope, employee.getId()));
        }
        return detail(scope, employee.getId());
    }

    @Transactional
    public EmployeeDetails update(AccessScope scope, UUID employeeId, EmployeeChange change) {
        var scoped = collaborators.timelines().requireWritable(scope, employeeId);
        var employee = scoped.employee();
        collaborators.versions().requireVersion(employee, change.expectedVersion());
        collaborators.uniqueness().ensureCpfFree(scope, change.data().cpf(), employeeId);
        collaborators.uniqueness().ensureEmailFree(scope.requireCompanyId(), change.data().email(), employeeId);
        var fields = new ArrayList<>(ChangedFields.between(employee.data(), change.data()));
        if (collaborators.admissions().move(scoped, change.admissionDate())) {
            fields.add(ADMISSION_DATE_FIELD);
        }
        if (!fields.isEmpty()) {
            saveChange(employee, change, fields);
        }
        return detail(scope, employeeId);
    }

    @Transactional(readOnly = true)
    public EmployeeDetails detail(AccessScope scope, UUID employeeId) {
        return collaborators.assembler().assemble(scope, collaborators.timelines().requireReadable(scope, employeeId));
    }

    private void saveChange(Employee employee, EmployeeChange change, List<String> fields) {
        employee.update(change.data(), clock.instant());
        if (fields.equals(List.of(ADMISSION_DATE_FIELD))) {
            collaborators.versions().increment(employee);
        }
        employees.flush();
        if (fields.contains(EMAIL_FIELD)) {
            invitations.emailChanged(employee.getCompanyId(), employee.getId());
        }
        collaborators.auditLog().record(AuditEntry.of("employee.updated", employee.getId(),
                Map.of("fields", List.copyOf(fields))).forCompany(employee.getCompanyId()));
    }
}
