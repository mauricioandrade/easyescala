package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeInvitationAccepted;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.workforce.data.EmployeeRepository;
import java.time.Clock;
import java.util.Map;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class EmployeeInvitationListener {

    private final EmployeeRepository employees;
    private final AuditLog auditLog;
    private final Clock clock;

    EmployeeInvitationListener(EmployeeRepository employees, AuditLog auditLog, Clock clock) {
        this.employees = employees;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @EventListener
    void on(EmployeeInvitationAccepted event) {
        var employee = employees.findByIdAndCompanyId(event.employeeId(), event.companyId())
                .orElseThrow(NotFoundException::new);
        employees.findByCompanyIdAndUserId(event.companyId(), event.userId())
                .filter(linked -> !linked.getId().equals(employee.getId()))
                .ifPresent(linked -> {
                    throw InvitationErrors.alreadyLinked();
                });
        employee.linkUser(event.userId(), clock.instant());
        employees.flush();
        auditLog.record(AuditEntry.of("employee.user-linked", employee.getId(),
                Map.of("userId", event.userId().toString())).forCompany(event.companyId()));
    }
}
