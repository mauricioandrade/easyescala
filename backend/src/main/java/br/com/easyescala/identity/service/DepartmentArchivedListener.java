package br.com.easyescala.identity.service;

import br.com.easyescala.company.DepartmentArchived;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.ManagerScopeRepository;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import java.util.Map;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class DepartmentArchivedListener {

    private final ManagerScopeRepository managerScopes;
    private final InvitationRepository invitations;
    private final AuditLog auditLog;

    DepartmentArchivedListener(ManagerScopeRepository managerScopes, InvitationRepository invitations,
            AuditLog auditLog) {
        this.managerScopes = managerScopes;
        this.invitations = invitations;
        this.auditLog = auditLog;
    }

    @EventListener
    void on(DepartmentArchived event) {
        var membershipIds = managerScopes.findMembershipIds(event.departmentId());
        managerScopes.deleteByDepartment(event.departmentId());
        invitations.removeDepartmentFromPending(event.departmentId());
        membershipIds.forEach(membershipId -> auditLog.record(AuditEntry.of("manager.scope-changed", membershipId,
                Map.of("removedDepartmentId", event.departmentId().toString(), "reason", "department-archived"))
                .forCompany(event.companyId())));
    }
}
