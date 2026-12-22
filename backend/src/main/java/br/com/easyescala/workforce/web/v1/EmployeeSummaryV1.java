package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.shared.privacy.CpfMasker;
import br.com.easyescala.workforce.service.EmployeeStatus;
import br.com.easyescala.workforce.service.EmployeeSummary;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeeSummaryV1(UUID id, String name, String maskedCpf, String jobTitle, RefV1 department,
        RefV1 establishment, EmployeeStatus status, LocalDate scheduledDismissalDate, String appAccess) {

    static EmployeeSummaryV1 from(EmployeeSummary summary) {
        var data = summary.employee().data();
        var timeline = summary.timeline();
        var department = summary.department();
        return new EmployeeSummaryV1(summary.employee().getId(), data.name(), CpfMasker.mask(data.cpf()),
                data.jobTitle(), department == null ? null : new RefV1(department.id(), department.name()),
                establishment(department), timeline.status(), timeline.scheduledDismissalDate().orElse(null),
                AppAccess.of(summary.employee()));
    }

    private static RefV1 establishment(DepartmentView department) {
        return department == null ? null : new RefV1(department.establishmentId(), department.establishmentName());
    }

    public record RefV1(UUID id, String name) {
    }
}
