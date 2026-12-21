package br.com.easyescala.identity;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.Invitation.Invitee;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.service.InvitationGuard;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.privacy.EmailMasker;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvitationService {

    private final InvitationRepository invitations;
    private final InvitationGuard guard;
    private final ApplicationEventPublisher events;
    private final AuditLog auditLog;
    private final Clock clock;

    InvitationService(InvitationRepository invitations, InvitationGuard guard, ApplicationEventPublisher events,
            AuditLog auditLog, Clock clock) {
        this.invitations = invitations;
        this.guard = guard;
        this.events = events;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional
    public InvitationView invite(NewInvitation request, UUID invitedBy) {
        var email = User.normalizeEmail(request.email());
        var now = clock.instant();
        guard.ensureCanInvite(request.companyId(), request.role(), email, now);
        var invitee = new Invitee(request.companyId(), email, request.name(), request.role());
        var invitation = invitations.save(new Invitation(invitee, invitedBy, now));
        issue(invitation, "invitation.created");
        return InvitationView.from(invitation, now);
    }

    @Transactional(readOnly = true)
    public Page<InvitationView> list(UUID companyId, InvitationStatus status, Pageable pageable) {
        var now = clock.instant();
        Page<Invitation> page;
        if (status == null) {
            page = invitations.findByCompanyId(companyId, pageable);
        } else if (status == InvitationStatus.PENDING) {
            page = invitations.findPending(companyId, now, pageable);
        } else if (status == InvitationStatus.EXPIRED) {
            page = invitations.findExpired(companyId, now, pageable);
        } else {
            page = invitations.findByCompanyIdAndStatus(companyId, status, pageable);
        }
        return page.map(invitation -> InvitationView.from(invitation, now));
    }

    @Transactional
    public InvitationView resend(UUID companyId, UUID invitationId) {
        var invitation = guard.requirePending(companyId, invitationId);
        invitation.invalidateToken(clock.instant());
        issue(invitation, "invitation.resent");
        return InvitationView.from(invitation, clock.instant());
    }

    @Transactional
    public void revoke(UUID companyId, UUID invitationId) {
        var invitation = guard.requirePending(companyId, invitationId);
        invitation.revoke(clock.instant());
        audit(invitation, "invitation.revoked");
    }

    private void issue(Invitation invitation, String auditType) {
        audit(invitation, auditType);
        events.publishEvent(new InvitationIssued(invitation.getId()));
    }

    private void audit(Invitation invitation, String type) {
        auditLog.record(AuditEntry.of(type, invitation.getId(), Map.of("email", EmailMasker.mask(invitation.getEmail()),
                "role", invitation.getRole().name())).forCompany(invitation.getCompanyId()));
    }
}
