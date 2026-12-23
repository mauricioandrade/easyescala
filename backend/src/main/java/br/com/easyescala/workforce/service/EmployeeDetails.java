package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.identity.AppAccessStatus;
import br.com.easyescala.workforce.data.Employee;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EmployeeDetails(Employee employee, EmployeeTimeline timeline, Map<UUID, DepartmentView> departments,
        List<EmployeeWarning> warnings, boolean readOnly, AppAccessStatus appAccess) {

    public DepartmentView currentDepartment() {
        return departments.get(timeline.currentPosting().departmentId());
    }
}
