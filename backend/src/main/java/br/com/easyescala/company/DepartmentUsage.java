package br.com.easyescala.company;

import java.util.UUID;

/**
 * Port implemented by the workforce module: employees that keep a department from being archived.
 */
public interface DepartmentUsage {

    long countBlockingEmployees(UUID departmentId);
}
