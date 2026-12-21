package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.Role;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MembershipRepository memberships;
    private final UserRepository users;
    private final InvitationRepository invitations;
    private final SessionTerminator sessionTerminator;
    private final AuditLog auditLog;
    private final Clock clock;

    MemberService(MembershipRepository memberships, UserRepository users, InvitationRepository invitations,
            SessionTerminator sessionTerminator, AuditLog auditLog, Clock clock) {
        this.memberships = memberships;
        this.users = users;
        this.invitations = invitations;
        this.sessionTerminator = sessionTerminator;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<MemberView> list(UUID companyId, Role role, MembershipStatus status, Pageable pageable) {
        var page = memberships.search(companyId, role, status, pageable);
        var userIds = page.getContent().stream().map(Membership::getUserId).toList();
        var byId = users.findAllById(userIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        return page.map(membership -> toView(membership, byId.get(membership.getUserId())));
    }

    @Transactional
    public MemberView changeStatus(UUID companyId, UUID membershipId, MembershipStatus status, UUID actorId) {
        var membership = memberships.findByIdAndCompanyId(membershipId, companyId).orElseThrow(NotFoundException::new);
        if (status == MembershipStatus.INACTIVE && membership.isActive()) {
            deactivate(membership, actorId);
        } else if (status == MembershipStatus.ACTIVE && !membership.isActive()) {
            membership.reactivate();
            audit(membership, "member.reactivated");
        }
        return toView(membership, users.findById(membership.getUserId()).orElseThrow(NotFoundException::new));
    }

    private void deactivate(Membership membership, UUID actorId) {
        if (membership.getUserId().equals(actorId)) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "cannot-deactivate-self",
                    "Você não pode desativar o seu próprio acesso.");
        }
        var activeAdmins = memberships.lockActiveAdmins(membership.getCompanyId());
        var isAdmin = membership.getRole() == Role.COMPANY_ADMIN;
        if (isAdmin && activeAdmins.stream().allMatch(admin -> admin.getId().equals(membership.getId()))) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "last-active-admin",
                    "A empresa precisa de pelo menos um administrador ativo.");
        }
        var now = clock.instant();
        membership.deactivate(actorId, now);
        invitations.findByCompanyIdAndInvitedByAndStatus(membership.getCompanyId(), membership.getUserId(),
                InvitationStatus.PENDING).forEach(invitation -> {
                    invitation.revoke(now);
                    auditLog.record(AuditEntry.of("invitation.revoked", invitation.getId(),
                            Map.of("reason", "inviter-deactivated")).forCompany(invitation.getCompanyId()));
                });
        audit(membership, "member.deactivated");
        sessionTerminator.terminateWhereActiveCompany(membership.getUserId(), membership.getCompanyId());
    }

    private void audit(Membership membership, String type) {
        auditLog.record(AuditEntry.of(type, membership.getId(), Map.of("userId", membership.getUserId().toString()))
                .forCompany(membership.getCompanyId()));
    }

    private static MemberView toView(Membership membership, User user) {
        return new MemberView(membership.getId(), membership.getUserId(), user.getName(), user.getEmail(),
                membership.getRole(), membership.getStatus());
    }
}
