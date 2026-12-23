package br.com.easyescala.identity;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.Invitation.Invitee;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.service.InvitationGuard;
import br.com.easyescala.identity.service.InvitationNotifier;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.Role;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Invitations of employee records (role {@code EMPLOYEE}). The workforce module checks the employee before calling. */
@Service
public class EmployeeInvitations {

    private final InvitationRepository invitations;
    private final InvitationGuard guard;
    private final InvitationNotifier notifier;
    private final Clock clock;

    EmployeeInvitations(InvitationRepository invitations, InvitationGuard guard, InvitationNotifier notifier,
            Clock clock) {
        this.invitations = invitations;
        this.guard = guard;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Creates the invitation or, when one is pending for the same e-mail, sends it again with a new token. */
    @Transactional
    public void invite(EmployeeInvitee invitee, UUID invitedBy) {
        var now = clock.instant();
        var email = User.normalizeEmail(invitee.email());
        var pending = pendingFor(invitee.companyId(), invitee.employeeId());
        if (pending.filter(found -> !found.isExpired(now) && found.getEmail().equals(email)).isPresent()) {
            pending.get().invalidateToken(now);
            notifier.issue(pending.get(), "invitation.resent");
            return;
        }
        pending.ifPresent(found -> close(found, now));
        guard.ensureNoPendingFor(invitee.companyId(), email, now);
        var invitation = new Invitation(new Invitee(invitee.companyId(), email, invitee.name(), Role.EMPLOYEE),
                invitedBy, now);
        invitation.targetEmployee(invitee.employeeId());
        invitations.save(invitation);
        notifier.issue(invitation, "invitation.created");
    }

    /** Revokes the pending invitation of the employee; 422 {@code invitation-not-pending} when there is none. */
    @Transactional
    public void revoke(UUID companyId, UUID employeeId) {
        var now = clock.instant();
        var invitation = pendingFor(companyId, employeeId).filter(found -> !found.isExpired(now))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "invitation-not-pending",
                        "Este convite não está mais pendente."));
        cancel(invitation, now);
    }

    /** Revokes the pending invitation of the employee, if any, for example after the e-mail changed. */
    @Transactional
    public void revokePending(UUID companyId, UUID employeeId) {
        pendingFor(companyId, employeeId).ifPresent(invitation -> cancel(invitation, clock.instant()));
    }

    private Optional<Invitation> pendingFor(UUID companyId, UUID employeeId) {
        return invitations.findPendingForEmployee(companyId, employeeId).stream().findFirst();
    }

    private void close(Invitation invitation, Instant now) {
        if (invitation.isExpired(now)) {
            invitation.expire(now);
        } else {
            cancel(invitation, now);
        }
        invitations.saveAndFlush(invitation);
    }

    private void cancel(Invitation invitation, Instant now) {
        invitation.revoke(now);
        notifier.audit(invitation, "invitation.revoked");
    }

    /** The employee record being invited. */
    public record EmployeeInvitee(UUID companyId, UUID employeeId, String name, String email) {
    }
}
