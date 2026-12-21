package br.com.easyescala.identity.service;

import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationRepository;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.TermsAcceptance;
import br.com.easyescala.identity.data.TermsAcceptanceRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.privacy.EmailMasker;
import br.com.easyescala.shared.security.TokenGenerator;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class InvitationTransactions {

    private final InvitationRepository invitations;
    private final UserRepository users;
    private final MembershipRepository memberships;
    private final TermsAcceptanceRepository termsAcceptances;
    private final CompanyDirectory companyDirectory;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final AuditLog auditLog;
    private final Clock clock;

    InvitationTransactions(InvitationRepository invitations, UserRepository users, MembershipRepository memberships,
            TermsAcceptanceRepository termsAcceptances, CompanyDirectory companyDirectory, PasswordPolicy passwordPolicy,
            PasswordEncoder passwordEncoder, AuditLog auditLog, Clock clock) {
        this.invitations = invitations;
        this.users = users;
        this.memberships = memberships;
        this.termsAcceptances = termsAcceptances;
        this.companyDirectory = companyDirectory;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional(noRollbackFor = BusinessException.class)
    InvitationPreview preview(String rawToken) {
        var invitation = usable(rawToken);
        var existingAccount = users.findByEmail(invitation.getEmail()).isPresent();
        var companyName = companyDirectory.findName(invitation.getCompanyId()).orElse("");
        return new InvitationPreview(companyName, invitation.getName(), existingAccount);
    }

    @Transactional(noRollbackFor = ExpiredInvitationException.class)
    AcceptedInvitation accept(String rawToken, Acceptance acceptance) {
        var invitation = usable(rawToken);
        var user = users.findByEmail(invitation.getEmail())
                .map(existing -> requireSameLoggedUser(existing, acceptance.sessionUserId()))
                .orElseGet(() -> newUser(invitation, acceptance.password()));
        if (memberships.findByCompanyIdAndUserId(invitation.getCompanyId(), user.getId()).isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, "already-member", "Esta pessoa já tem acesso à empresa.");
        }
        var now = clock.instant();
        memberships.save(new Membership(invitation.getCompanyId(), user.getId(), invitation.getRole(), now));
        termsAcceptances.save(new TermsAcceptance(user.getId(), acceptance.termsVersion(), acceptance.privacyVersion(), now));
        invitation.accept(user.getId(), now);
        auditLog.record(AuditEntry.of("invitation.accepted", invitation.getId(),
                Map.of("email", EmailMasker.mask(invitation.getEmail()), "userId", user.getId().toString()))
                .forCompany(invitation.getCompanyId()));
        return new AcceptedInvitation(user.getId(), invitation.getCompanyId());
    }

    private Invitation usable(String rawToken) {
        var invitation = invitations.findByTokenHash(TokenGenerator.hash(rawToken))
                .filter(found -> found.getStatus() == InvitationStatus.PENDING)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "invitation-invalid",
                        "Este convite não é válido. Peça um novo convite ao administrador da empresa."));
        var now = clock.instant();
        if (invitation.isExpired(now)) {
            invitation.expire(now);
            throw new ExpiredInvitationException();
        }
        return invitation;
    }

    private static User requireSameLoggedUser(User existing, UUID sessionUserId) {
        if (!existing.getId().equals(sessionUserId) || existing.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "login-required",
                    "Você já tem uma conta com este e-mail. Entre com ela para aceitar o convite.");
        }
        return existing;
    }

    private User newUser(Invitation invitation, String password) {
        passwordPolicy.validate(password);
        var now = clock.instant();
        var user = User.member(invitation.getEmail(), invitation.getName(), now);
        user.changePassword(passwordEncoder.encode(password), now);
        return users.save(user);
    }

    record InvitationPreview(String companyName, String inviteeName, boolean existingAccount) {
    }

    record Acceptance(String password, String termsVersion, String privacyVersion, UUID sessionUserId) {
    }

    record AcceptedInvitation(UUID userId, UUID companyId) {
    }

    static final class ExpiredInvitationException extends BusinessException {

        ExpiredInvitationException() {
            super(HttpStatus.GONE, "invitation-expired",
                    "Este convite expirou. Peça um novo convite ao administrador da empresa.");
        }
    }
}
