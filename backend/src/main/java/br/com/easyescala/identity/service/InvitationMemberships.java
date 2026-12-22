package br.com.easyescala.identity.service;

import br.com.easyescala.identity.EmployeeInvitationAccepted;
import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
class InvitationMemberships {

    private final MembershipRepository memberships;
    private final ManagerScopeWriter scopeWriter;
    private final ApplicationEventPublisher events;

    InvitationMemberships(MembershipRepository memberships, ManagerScopeWriter scopeWriter,
            ApplicationEventPublisher events) {
        this.memberships = memberships;
        this.scopeWriter = scopeWriter;
        this.events = events;
    }

    void join(Invitation invitation, UUID userId, Instant now) {
        var existing = memberships.findByCompanyIdAndUserId(invitation.getCompanyId(), userId);
        if (existing.filter(membership -> !keepsCurrentRole(invitation, membership)).isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, "already-member", "Esta pessoa já tem acesso à empresa.");
        }
        if (existing.isEmpty()) {
            var membership = memberships.save(new Membership(invitation.getCompanyId(), userId, invitation.getRole(),
                    now));
            scopeWriter.grant(membership, invitation.getDepartmentIds(), invitation.getInvitedBy());
        }
        if (invitation.getRole() == Role.EMPLOYEE) {
            events.publishEvent(new EmployeeInvitationAccepted(invitation.getCompanyId(), invitation.getEmployeeId(),
                    userId));
        }
    }

    private static boolean keepsCurrentRole(Invitation invitation, Membership membership) {
        return invitation.getRole() == Role.EMPLOYEE && membership.getRole() != Role.EMPLOYEE;
    }
}
