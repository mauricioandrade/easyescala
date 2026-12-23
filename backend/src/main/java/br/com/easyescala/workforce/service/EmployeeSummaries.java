package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.identity.EmployeeAppAccess;
import br.com.easyescala.workforce.data.Employee;
import br.com.easyescala.workforce.data.EmployeeRepository;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class EmployeeSummaries {

    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;
    private final DepartmentDirectory departments;
    private final EmployeeAppAccess appAccess;

    EmployeeSummaries(EmployeeRepository employees, EmployeeTimelines timelines, DepartmentDirectory departments,
            EmployeeAppAccess appAccess) {
        this.employees = employees;
        this.timelines = timelines;
        this.departments = departments;
        this.appAccess = appAccess;
    }

    List<EmployeeSummary> of(UUID companyId, List<UUID> ids) {
        var byId = employees.findAllById(ids).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        var timelineById = timelines.of(ids);
        var departmentIds = timelineById.values().stream().map(t -> t.currentPosting().departmentId()).toList();
        var departmentById = departments.findAnyIn(companyId, departmentIds).stream()
                .collect(Collectors.toMap(DepartmentView::id, Function.identity()));
        var accessById = appAccess.statusOf(companyId, byId.values().stream().map(AccessTargets::of).toList());
        return ids.stream().map(id -> {
            var timeline = timelineById.get(id);
            return new EmployeeSummary(byId.get(id), timeline,
                    departmentById.get(timeline.currentPosting().departmentId()), accessById.get(id));
        }).toList();
    }
}
