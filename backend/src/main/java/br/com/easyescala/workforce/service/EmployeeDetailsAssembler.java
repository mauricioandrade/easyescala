package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.identity.EmployeeAppAccess;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class EmployeeDetailsAssembler {

    private final DepartmentDirectory departments;
    private final ContractHoursWarnings warnings;
    private final EmployeeAppAccess appAccess;

    EmployeeDetailsAssembler(DepartmentDirectory departments, ContractHoursWarnings warnings,
            EmployeeAppAccess appAccess) {
        this.departments = departments;
        this.warnings = warnings;
        this.appAccess = appAccess;
    }

    EmployeeDetails assemble(AccessScope scope, ScopedEmployee scoped) {
        var timeline = scoped.timeline();
        var ids = timeline.postings().stream().map(Posting::departmentId).distinct().toList();
        var byId = departments.findAnyIn(scope.requireCompanyId(), ids).stream()
                .collect(Collectors.toMap(DepartmentView::id, Function.identity()));
        var admission = timeline.lastEmployment().admissionDate();
        var reference = admission.isAfter(timeline.today()) ? admission : timeline.today();
        var contractWarnings = warnings.evaluate(scoped.employee().data().weeklyContractMinutes(), reference);
        var employee = scoped.employee();
        var access = appAccess.statusOf(employee.getCompanyId(), List.of(AccessTargets.of(employee)));
        return new EmployeeDetails(employee, timeline, byId, contractWarnings, !timeline.isWritableBy(scope),
                access.get(employee.getId()));
    }
}
