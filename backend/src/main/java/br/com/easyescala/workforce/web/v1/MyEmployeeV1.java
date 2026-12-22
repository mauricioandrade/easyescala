package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.EmployeeStatus;
import br.com.easyescala.workforce.service.MyEmployee;
import br.com.easyescala.workforce.web.v1.EmployeeSummaryV1.RefV1;

public record MyEmployeeV1(String name, String jobTitle, RefV1 department, RefV1 establishment,
        EmployeeStatus status) {

    static MyEmployeeV1 from(MyEmployee mine) {
        var data = mine.employee().data();
        var department = mine.department();
        return new MyEmployeeV1(data.name(), data.jobTitle(),
                department == null ? null : new RefV1(department.id(), department.name()),
                department == null ? null : new RefV1(department.establishmentId(), department.establishmentName()),
                mine.status());
    }
}
