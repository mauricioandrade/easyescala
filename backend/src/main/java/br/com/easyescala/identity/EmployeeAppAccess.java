package br.com.easyescala.identity;

import br.com.easyescala.identity.EmployeeAccess.EmployeeAccessTarget;
import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import java.time.Clock;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads the app access of employee records in bulk, for lists and details.
 */
@Service
public class EmployeeAppAccess {

    private final MembershipRepository memberships;
    private final InvitationRepository invitations;
    private final Clock clock;

    EmployeeAppAccess(MembershipRepository memberships, InvitationRepository invitations, Clock clock) {
        this.memberships = memberships;
        this.invitations = invitations;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Map<UUID, AppAccessStatus> statusOf(UUID companyId, Collection<EmployeeAccessTarget> targets) {
        if (targets.isEmpty()) {
            return Map.of();
        }
        var userIds = targets.stream().map(EmployeeAccessTarget::userId).filter(Objects::nonNull).toList();
        var membershipByUser = userIds.isEmpty() ? Map.<UUID, Membership>of()
                : memberships.findByCompanyIdAndUserIdIn(companyId, userIds).stream()
                        .collect(Collectors.toMap(Membership::getUserId, Function.identity()));
        var invited = invitedEmployees(companyId, targets);
        return targets.stream().collect(Collectors.toMap(EmployeeAccessTarget::employeeId,
                target -> status(target, membershipByUser, invited)));
    }

    private Set<UUID> invitedEmployees(UUID companyId, Collection<EmployeeAccessTarget> targets) {
        var now = clock.instant();
        var employeeIds = targets.stream().map(EmployeeAccessTarget::employeeId).toList();
        return invitations.findPendingForEmployees(companyId, employeeIds).stream()
                .filter(invitation -> !invitation.isExpired(now)).map(Invitation::getEmployeeId)
                .collect(Collectors.toSet());
    }

    private static AppAccessStatus status(EmployeeAccessTarget target, Map<UUID, Membership> membershipByUser,
            Set<UUID> invited) {
        var membership = target.userId() == null ? null : membershipByUser.get(target.userId());
        if (membership != null) {
            return membership.isActive() ? AppAccessStatus.ACTIVE : AppAccessStatus.INACTIVE;
        }
        return invited.contains(target.employeeId()) ? AppAccessStatus.INVITED : AppAccessStatus.NONE;
    }
}
