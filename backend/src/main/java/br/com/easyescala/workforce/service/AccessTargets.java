package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeAccess.EmployeeAccessTarget;
import br.com.easyescala.workforce.data.Employee;

final class AccessTargets {

    private AccessTargets() {
    }

    static EmployeeAccessTarget of(Employee employee) {
        return new EmployeeAccessTarget(employee.getCompanyId(), employee.getId(), employee.getUserId());
    }
}
