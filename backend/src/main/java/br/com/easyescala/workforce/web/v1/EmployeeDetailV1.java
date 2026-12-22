package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.EmployeeDetails;
import br.com.easyescala.workforce.service.EmployeeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EmployeeDetailV1(UUID id, String name, String cpf, String email, String jobTitle,
        BigDecimal weeklyContractHours, boolean unhealthy, boolean hypersufficient, EmployeeStatus status,
        LocalDate admissionDate, LocalDate scheduledDismissalDate, DepartmentRefV1 department,
        PendingTransferV1 pendingTransfer, String appAccess, boolean readOnly, EmployeeHistoryV1 history,
        List<WarningV1> warnings) {

    static EmployeeDetailV1 from(EmployeeDetails details) {
        var data = details.employee().data();
        var timeline = details.timeline();
        var pending = timeline.pendingPosting().map(posting -> new PendingTransferV1(posting.id(),
                DepartmentRefV1.from(details.departments().get(posting.departmentId())), posting.startDate()));
        return new EmployeeDetailV1(details.employee().getId(), data.name(), data.cpf(), data.email(),
                data.jobTitle(), ContractHours.toHours(data.weeklyContractMinutes()), data.unhealthy(),
                data.hypersufficient(), timeline.status(), timeline.lastEmployment().admissionDate(),
                timeline.scheduledDismissalDate().orElse(null), DepartmentRefV1.from(details.currentDepartment()),
                pending.orElse(null), details.employee().getUserId() == null ? "NONE" : "ACTIVE",
                details.readOnly(), EmployeeHistoryV1.from(details),
                details.warnings().stream().map(WarningV1::from).toList());
    }

    public record PendingTransferV1(UUID id, DepartmentRefV1 department, LocalDate startDate) {
    }
}
