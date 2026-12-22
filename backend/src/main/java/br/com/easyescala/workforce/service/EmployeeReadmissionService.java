package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeAccess;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.DepartmentAssignment;
import br.com.easyescala.workforce.data.DepartmentAssignment.Placement;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.Employment;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeReadmissionService {

    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final EmployeeCommands commands;
    private final EmployeeCollaborators collaborators;
    private final EmployeeAccess access;

    EmployeeReadmissionService(EmploymentRepository employments, DepartmentAssignmentRepository assignments,
            EmployeeCommands commands, EmployeeCollaborators collaborators, EmployeeAccess access) {
        this.employments = employments;
        this.assignments = assignments;
        this.commands = commands;
        this.collaborators = collaborators;
        this.access = access;
    }

    @Transactional
    public EmployeeDetails readmit(AccessScope scope, UUID employeeId, Readmission readmission) {
        var scoped = commands.writable(scope, employeeId, readmission.expectedVersion());
        var admission = readmission.admissionDate();
        EmploymentRules.ensureCanReadmit(scoped.timeline(), admission);
        commands.requireWritableDepartment(scope, readmission.departmentId());
        var employee = scoped.employee();
        collaborators.uniqueness().ensureEmailFree(employee.getCompanyId(), employee.data().email(), employeeId);
        collaborators.limit().ensureRoomFor(employee.getCompanyId(), new EmploymentPeriod(admission, null),
                employeeId);
        var actor = commands.actor(scope);
        employments.save(new Employment(employee, admission, actor));
        assignments.save(new DepartmentAssignment(employee, new Placement(readmission.departmentId(), admission),
                actor));
        commands.record(scoped, "employee.readmitted", Map.of("admissionDate", admission.toString(),
                "departmentId", readmission.departmentId().toString()));
        if (!admission.isAfter(scoped.timeline().today())) {
            access.restore(AccessTargets.of(employee));
        }
        return commands.detail(scope, employeeId);
    }
}
