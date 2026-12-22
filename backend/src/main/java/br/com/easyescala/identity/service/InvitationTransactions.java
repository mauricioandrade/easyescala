package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.TermsAcceptance;
import br.com.easyescala.identity.data.TermsAcceptanceRepository;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import br.com.easyescala.identity.service.InvitationLookup.ExpiredInvitationException;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.privacy.EmailMasker;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class InvitationTransactions {

    private final InvitationLookup lookup;
    private final UserRepository users;
    private final MembershipRepository memberships;
    private final ManagerScopeWriter scopeWriter;
    private final TermsAcceptanceRepository termsAcceptances;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final AuditLog auditLog;
    private final Clock clock;

    InvitationTransactions(InvitationLookup lookup, UserRepository users, MembershipRepository memberships,
            ManagerScopeWriter scopeWriter, TermsAcceptanceRepository termsAcceptances,
            PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder, AuditLog auditLog, Clock clock) {
        this.lookup = lookup;
        this.users = users;
        this.memberships = memberships;
        this.scopeWriter = scopeWriter;
        this.termsAcceptances = termsAcceptances;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    @Transactional(noRollbackFor = ExpiredInvitationException.class)
    AcceptedInvitation accept(String rawToken, Acceptance acceptance) {
        var invitation = lookup.usable(rawToken);
        var user = users.findByEmail(invitation.getEmail())
                .map(existing -> requireSameLoggedUser(existing, acceptance.sessionUserId()))
                .orElseGet(() -> newUser(invitation, acceptance.password()));
        if (memberships.findByCompanyIdAndUserId(invitation.getCompanyId(), user.getId()).isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, "already-member", "Esta pessoa já tem acesso à empresa.");
        }
        var now = clock.instant();
        var membership = memberships.save(new Membership(invitation.getCompanyId(), user.getId(), invitation.getRole(),
                now));
        scopeWriter.grant(membership, invitation.getDepartmentIds(), invitation.getInvitedBy());
        termsAcceptances.save(new TermsAcceptance(user.getId(), acceptance.termsVersion(), acceptance.privacyVersion(),
                now));
        invitation.accept(user.getId(), now);
        auditLog.record(AuditEntry.of("invitation.accepted", invitation.getId(),
                Map.of("email", EmailMasker.mask(invitation.getEmail()), "userId", user.getId().toString()))
                .forCompany(invitation.getCompanyId()));
        return new AcceptedInvitation(user.getId(), invitation.getCompanyId());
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

    record Acceptance(String password, String termsVersion, String privacyVersion, UUID sessionUserId) {
    }

    record AcceptedInvitation(UUID userId, UUID companyId) {
    }
}
