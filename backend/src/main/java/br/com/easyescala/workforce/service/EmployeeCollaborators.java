package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.EmployeeVersions;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
record EmployeeCollaborators(EmployeeTimelines timelines, EmployeeUniqueness uniqueness,
        EmployeeDetailsAssembler assembler, DepartmentDirectory departments, AuditLog auditLog,
        EmployeeVersions versions, AdmissionDateEditor admissions, EmployeeLimit limit) {

    void requireWritableDepartment(AccessScope scope, UUID departmentId) {
        departments.findActive(scope.requireCompanyId(), departmentId)
                .filter(department -> scope.canAccessDepartment(department.id()))
                .orElseThrow(NotFoundException::new);
    }
}
