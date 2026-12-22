package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.identity.AppAccessStatus;
import br.com.easyescala.workforce.data.Employee;

public record EmployeeSummary(Employee employee, EmployeeTimeline timeline, DepartmentView department,
        AppAccessStatus appAccess) {
}
