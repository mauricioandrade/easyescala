package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.ManagerScopeRepository;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.Role;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagerScopeService {

    private final MembershipRepository memberships;
    private final ManagerScopeRepository managerScopes;
    private final ManagerDepartments managerDepartments;
    private final ManagerScopeWriter writer;
    private final MemberViews views;
    private final AuditLog auditLog;

    ManagerScopeService(MembershipRepository memberships, ManagerScopeRepository managerScopes,
            ManagerDepartments managerDepartments, ManagerScopeWriter writer, MemberViews views, AuditLog auditLog) {
        this.memberships = memberships;
        this.managerScopes = managerScopes;
        this.managerDepartments = managerDepartments;
        this.writer = writer;
        this.views = views;
        this.auditLog = auditLog;
    }

    @Transactional
    public MemberView changeDepartments(UUID companyId, UUID membershipId, Set<UUID> departmentIds, UUID actorId) {
        var membership = memberships.findByIdAndCompanyId(membershipId, companyId).orElseThrow(NotFoundException::new);
        if (membership.getRole() != Role.MANAGER) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "not-a-manager",
                    "Só gestores têm setores atribuídos.");
        }
        var wanted = managerDepartments.requireFor(companyId, Role.MANAGER, departmentIds);
        var current = Set.copyOf(managerScopes.findDepartmentIds(membershipId));
        replace(membership, current, wanted, actorId);
        return views.toView(membership);
    }

    private void replace(Membership membership, Set<UUID> current, Set<UUID> wanted, UUID actorId) {
        var removed = new HashSet<>(current);
        removed.removeAll(wanted);
        var added = new HashSet<>(wanted);
        added.removeAll(current);
        if (removed.isEmpty() && added.isEmpty()) {
            return;
        }
        if (!removed.isEmpty()) {
            managerScopes.deleteDepartments(membership.getId(), removed);
        }
        writer.grant(membership, added, actorId);
        auditLog.record(AuditEntry.of("manager.scope-changed", membership.getId(),
                Map.of("from", current.stream().map(UUID::toString).sorted().toList(),
                        "to", wanted.stream().map(UUID::toString).sorted().toList()))
                .forCompany(membership.getCompanyId()));
    }
}
