package br.com.easyescala.company.service;

import br.com.easyescala.company.DepartmentUsage;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Placeholder until the workforce module implements the port: no department has employees.
 */
@Component
class NoEmployeesYetDepartmentUsage implements DepartmentUsage {

    @Override
    public long countBlockingEmployees(UUID departmentId) {
        return 0L;
    }
}
