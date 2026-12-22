package br.com.easyescala.identity;

import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.service.SessionTerminator;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.tenant.Role;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * App access of an employee record, driven by the workforce module on dismissal and readmission dates.
 * Only memberships with role {@code EMPLOYEE} change; both operations are idempotent.
 */
@Service
public class EmployeeAccess {

    private final MembershipRepository memberships;
    private final InvitationRepository invitations;
    private final SessionTerminator sessions;
    private final AuditLog auditLog;
    private final Clock clock;

    EmployeeAccess(MembershipRepository memberships, InvitationRepository invitations, SessionTerminator sessions,
            AuditLog auditLog, Clock clock) {
        this.memberships = memberships;
        this.invitations = invitations;
        this.sessions = sessions;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional
    public void revoke(EmployeeAccessTarget target) {
        var now = clock.instant();
        invitations.findPendingForEmployee(target.companyId(), target.employeeId())
                .forEach(invitation -> invitation.revoke(now));
        employeeMembership(target).filter(Membership::isActive).ifPresent(membership -> {
            membership.deactivate(null, now);
            sessions.terminateWhereActiveCompany(membership.getUserId(), membership.getCompanyId());
            audit("employee-access.revoked", target);
        });
    }

    @Transactional
    public void restore(EmployeeAccessTarget target) {
        employeeMembership(target).filter(membership -> !membership.isActive()).ifPresent(membership -> {
            membership.reactivate();
            audit("employee-access.restored", target);
        });
    }

    private Optional<Membership> employeeMembership(EmployeeAccessTarget target) {
        if (target.userId() == null) {
            return Optional.empty();
        }
        return memberships.findByCompanyIdAndUserId(target.companyId(), target.userId())
                .filter(membership -> membership.getRole() == Role.EMPLOYEE);
    }

    private void audit(String type, EmployeeAccessTarget target) {
        auditLog.record(AuditEntry.of(type, target.employeeId(), Map.of("userId", target.userId().toString()))
                .forCompany(target.companyId()));
    }

    /**
     * The employee record and, once linked, its user.
     */
    public record EmployeeAccessTarget(UUID companyId, UUID employeeId, UUID userId) {
    }
}
