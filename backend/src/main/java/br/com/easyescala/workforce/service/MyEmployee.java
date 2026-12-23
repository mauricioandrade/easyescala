package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.workforce.data.Employee;

public record MyEmployee(Employee employee, EmployeeStatus status, DepartmentView department) {
}
