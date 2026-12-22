package br.com.easyescala.workforce.service;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class EmployeeDetailsAssembler {

    private final DepartmentDirectory departments;
    private final ContractHoursWarnings warnings;

    EmployeeDetailsAssembler(DepartmentDirectory departments, ContractHoursWarnings warnings) {
        this.departments = departments;
        this.warnings = warnings;
    }

    EmployeeDetails assemble(AccessScope scope, ScopedEmployee scoped) {
        var timeline = scoped.timeline();
        var ids = timeline.postings().stream().map(Posting::departmentId).distinct().toList();
        var byId = departments.findAnyIn(scope.requireCompanyId(), ids).stream()
                .collect(Collectors.toMap(DepartmentView::id, Function.identity()));
        var admission = timeline.lastEmployment().admissionDate();
        var reference = admission.isAfter(timeline.today()) ? admission : timeline.today();
        var contractWarnings = warnings.evaluate(scoped.employee().data().weeklyContractMinutes(), reference);
        return new EmployeeDetails(scoped.employee(), timeline, byId, contractWarnings, !timeline.isWritableBy(scope));
    }
}
