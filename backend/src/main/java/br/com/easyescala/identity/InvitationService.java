package br.com.easyescala.identity;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.Invitation.Invitee;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.privacy.EmailMasker;
import br.com.easyescala.shared.tenant.Role;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvitationService {

    private final InvitationRepository invitations;
    private final UserRepository users;
    private final MembershipRepository memberships;
    private final ApplicationEventPublisher events;
    private final AuditLog auditLog;
    private final Clock clock;

    InvitationService(InvitationRepository invitations, UserRepository users, MembershipRepository memberships,
            ApplicationEventPublisher events, AuditLog auditLog, Clock clock) {
        this.invitations = invitations;
        this.users = users;
        this.memberships = memberships;
        this.events = events;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional
    public InvitationView invite(NewInvitation request, UUID invitedBy) {
        if (request.role() != Role.COMPANY_ADMIN) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "role-not-allowed",
                    "Por enquanto só é possível convidar administradores da empresa.");
        }
        var email = User.normalizeEmail(request.email());
        var now = clock.instant();
        rejectExistingMember(request.companyId(), email);
        invitations.findByCompanyIdAndEmailAndStatus(request.companyId(), email, InvitationStatus.PENDING)
                .ifPresent(pending -> {
                    if (!pending.isExpired(now)) {
                        throw new BusinessException(HttpStatus.CONFLICT, "invitation-pending",
                                "Já existe um convite pendente para este e-mail.");
                    }
                    pending.expire(now);
                    invitations.saveAndFlush(pending);
                });
        var invitee = new Invitee(request.companyId(), email, request.name(), request.role());
        var invitation = invitations.save(new Invitation(invitee, invitedBy, now));
        issue(invitation, "invitation.created");
        return InvitationView.from(invitation, now);
    }

    private void rejectExistingMember(UUID companyId, String email) {
        users.findByEmail(email)
                .flatMap(user -> memberships.findByCompanyIdAndUserId(companyId, user.getId()))
                .ifPresent(membership -> {
                    throw new BusinessException(HttpStatus.CONFLICT, "already-member",
                            "Esta pessoa já tem acesso à empresa.");
                });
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
        var invitation = pending(companyId, invitationId);
        invitation.invalidateToken(clock.instant());
        issue(invitation, "invitation.resent");
        return InvitationView.from(invitation, clock.instant());
    }

    @Transactional
    public void revoke(UUID companyId, UUID invitationId) {
        var invitation = pending(companyId, invitationId);
        invitation.revoke(clock.instant());
        audit(invitation, "invitation.revoked");
    }

    private Invitation pending(UUID companyId, UUID invitationId) {
        var invitation = invitations.findByIdAndCompanyId(invitationId, companyId).orElseThrow(NotFoundException::new);
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "invitation-not-pending",
                    "Este convite não está mais pendente.");
        }
        return invitation;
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
