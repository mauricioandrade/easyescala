package br.com.easyescala.identity.service;

import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import br.com.easyescala.identity.service.SessionView.MembershipInfo;
import br.com.easyescala.identity.service.SessionView.UserInfo;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.Clock;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final MembershipRepository memberships;
    private final CompanyDirectory companyDirectory;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;
    private final LoginAttemptPolicy attemptPolicy;
    private final SessionTerminator sessionTerminator;
    private final Clock clock;
    private final String dummyHash;

    AuthService(UserRepository users, MembershipRepository memberships, CompanyDirectory companyDirectory,
            PasswordEncoder passwordEncoder, PasswordPolicy passwordPolicy, LoginAttemptPolicy attemptPolicy,
            SessionTerminator sessionTerminator, Clock clock) {
        this.users = users;
        this.memberships = memberships;
        this.companyDirectory = companyDirectory;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicy = passwordPolicy;
        this.attemptPolicy = attemptPolicy;
        this.sessionTerminator = sessionTerminator;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public LoginResult login(String email, String password) {
        return TenantContext.runAsSystem(() -> {
            var user = users.findByEmail(User.normalizeEmail(email)).orElse(null);
            if (user == null) {
                matches(password, dummyHash);
                throw new InvalidCredentialsException();
            }
            authenticate(user, password);
            var active = memberships.findByUserIdAndStatus(user.getId(), MembershipStatus.ACTIVE);
            var activeCompany = active.size() == 1 ? active.getFirst().getCompanyId() : null;
            return new LoginResult(user.getId(), activeCompany);
        });
    }

    private boolean matches(String rawPassword, String hash) {
        return PasswordPolicy.fitsHash(rawPassword) && passwordEncoder.matches(rawPassword, hash);
    }

    private void authenticate(User user, String password) {
        var now = clock.instant();
        if (attemptPolicy.isLocked(user, now)) {
            matches(password, dummyHash);
            throw new InvalidCredentialsException();
        }
        var valid = user.canLogIn() && matches(password, user.getPasswordHash());
        if (!valid) {
            attemptPolicy.registerFailure(user, now);
            users.save(user);
            throw new InvalidCredentialsException();
        }
        attemptPolicy.registerSuccess(user);
        users.save(user);
    }

    public SessionView session(UUID userId, UUID activeCompanyId) {
        return TenantContext.runAsSystem(() -> {
            var user = users.findById(userId).orElseThrow(NotFoundException::new);
            var info = new UserInfo(user.getId(), user.getName(), user.getEmail(), user.isPlatformAdmin());
            var list = memberships.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE).stream()
                    .map(this::toInfo)
                    .toList();
            return new SessionView(info, list, activeCompanyId);
        });
    }

    private MembershipInfo toInfo(Membership membership) {
        var name = companyDirectory.findName(membership.getCompanyId()).orElse("");
        return new MembershipInfo(membership.getCompanyId(), name, membership.getRole());
    }

    public void requireActiveMembership(UUID userId, UUID companyId) {
        TenantContext.runAsSystem(() -> memberships
                .findByCompanyIdAndUserIdAndStatus(companyId, userId, MembershipStatus.ACTIVE)
                .orElseThrow(NotFoundException::new));
    }

    public Optional<RequestIdentity> resolve(UUID userId, UUID activeCompanyId) {
        return TenantContext.runAsSystem(() -> users.findById(userId)
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .flatMap(user -> scopeFor(user, activeCompanyId)));
    }

    private Optional<RequestIdentity> scopeFor(User user, UUID activeCompanyId) {
        if (user.isPlatformAdmin()) {
            return Optional.of(new RequestIdentity(user.getId(), Optional.of(AccessScope.platformAdmin(user.getId()))));
        }
        if (activeCompanyId == null) {
            return Optional.of(new RequestIdentity(user.getId(), Optional.empty()));
        }
        return memberships.findByCompanyIdAndUserIdAndStatus(activeCompanyId, user.getId(), MembershipStatus.ACTIVE)
                .map(membership -> new RequestIdentity(user.getId(), Optional.of(
                        new AccessScope(user.getId(), activeCompanyId, membership.getRole(), Set.of()))));
    }

    public void changePassword(UUID userId, PasswordChange change) {
        var user = users.findById(userId).orElseThrow(NotFoundException::new);
        if (!matches(change.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "wrong-current-password",
                    "A senha atual está incorreta.");
        }
        passwordPolicy.validate(change.newPassword());
        user.changePassword(passwordEncoder.encode(change.newPassword()), clock.instant());
        users.save(user);
        sessionTerminator.terminateAllExcept(userId, change.currentSessionId());
    }

    public record PasswordChange(String currentPassword, String newPassword, String currentSessionId) {
    }
}
