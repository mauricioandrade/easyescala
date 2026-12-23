package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.EmployeeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MyEmployeeService {

    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;
    private final DepartmentDirectory departments;

    MyEmployeeService(EmployeeRepository employees, EmployeeTimelines timelines, DepartmentDirectory departments) {
        this.employees = employees;
        this.timelines = timelines;
        this.departments = departments;
    }

    @Transactional(readOnly = true)
    public MyEmployee find(AccessScope scope) {
        var companyId = scope.requireCompanyId();
        var employee = employees.findByCompanyIdAndUserId(companyId, scope.userId())
                .orElseThrow(NotFoundException::new);
        var timeline = timelines.of(employee.getId());
        var departmentId = timeline.currentPosting().departmentId();
        var department = departments.findAnyIn(companyId, List.of(departmentId)).stream().findFirst().orElse(null);
        return new MyEmployee(employee, timeline.status(), department);
    }
}
