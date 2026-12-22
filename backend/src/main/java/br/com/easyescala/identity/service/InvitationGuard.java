package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class InvitationGuard {

    private static final Set<Role> INVITABLE_HERE = Set.of(Role.COMPANY_ADMIN, Role.MANAGER);

    private final InvitationRepository invitations;
    private final UserRepository users;
    private final MembershipRepository memberships;

    InvitationGuard(InvitationRepository invitations, UserRepository users, MembershipRepository memberships) {
        this.invitations = invitations;
        this.users = users;
        this.memberships = memberships;
    }

    public void ensureCanInvite(UUID companyId, Role role, String email, Instant now) {
        if (!INVITABLE_HERE.contains(role)) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "role-not-allowed",
                    "Funcionários são convidados pela tela do funcionário.");
        }
        rejectExistingMember(companyId, email);
        ensureNoPendingFor(companyId, email, now);
    }

    public void ensureNoPendingFor(UUID companyId, String email, Instant now) {
        invitations.findByCompanyIdAndEmailAndStatus(companyId, email, InvitationStatus.PENDING)
                .ifPresent(pending -> {
                    if (!pending.isExpired(now)) {
                        throw new BusinessException(HttpStatus.CONFLICT, "invitation-pending",
                                "Já existe um convite pendente para este e-mail.");
                    }
                    pending.expire(now);
                    invitations.saveAndFlush(pending);
                });
    }

    public Invitation requirePending(UUID companyId, UUID invitationId) {
        var invitation = invitations.findByIdAndCompanyId(invitationId, companyId).orElseThrow(NotFoundException::new);
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "invitation-not-pending",
                    "Este convite não está mais pendente.");
        }
        return invitation;
    }

    private void rejectExistingMember(UUID companyId, String email) {
        users.findByEmail(email)
                .flatMap(user -> memberships.findByCompanyIdAndUserId(companyId, user.getId()))
                .ifPresent(membership -> {
                    throw new BusinessException(HttpStatus.CONFLICT, "already-member",
                            "Esta pessoa já tem acesso à empresa.");
                });
    }
}
