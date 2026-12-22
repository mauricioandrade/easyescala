package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.workforce.data.EmployeeVersions;
import org.springframework.stereotype.Component;

@Component
record EmployeeCollaborators(EmployeeTimelines timelines, EmployeeUniqueness uniqueness,
        EmployeeDetailsAssembler assembler, DepartmentDirectory departments, AuditLog auditLog,
        EmployeeVersions versions, AdmissionDateEditor admissions, EmployeeLimit limit) {
}
