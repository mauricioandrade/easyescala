package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.shared.audit.AuditLog;
import org.springframework.stereotype.Component;

@Component
record EmployeeCollaborators(EmployeeTimelines timelines, EmployeeUniqueness uniqueness,
        EmployeeDetailsAssembler assembler, DepartmentDirectory departments, AuditLog auditLog) {
}
