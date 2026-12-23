package br.com.easyescala.identity.service;

import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.service.SessionView.MembershipInfo;
import br.com.easyescala.identity.service.SessionView.UserInfo;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final MembershipRepository memberships;
    private final CompanyDirectory companyDirectory;
    private final PasswordChecker passwordChecker;
    private final LoginAttemptPolicy attemptPolicy;
    private final Clock clock;

    AuthService(UserRepository users, MembershipRepository memberships, CompanyDirectory companyDirectory,
            PasswordChecker passwordChecker, LoginAttemptPolicy attemptPolicy, Clock clock) {
        this.users = users;
        this.memberships = memberships;
        this.companyDirectory = companyDirectory;
        this.passwordChecker = passwordChecker;
        this.attemptPolicy = attemptPolicy;
        this.clock = clock;
    }

    public LoginResult login(String email, String password) {
        return TenantContext.runAsSystem(() -> {
            var user = users.findByEmail(User.normalizeEmail(email)).orElse(null);
            if (user == null) {
                passwordChecker.spendTimeOnDummyHash(password);
                throw new InvalidCredentialsException();
            }
            authenticate(user, password);
            var active = memberships.findByUserIdAndStatus(user.getId(), MembershipStatus.ACTIVE);
            if (active.isEmpty() && !user.isPlatformAdmin()) {
                throw new AccessEndedException();
            }
            var activeCompany = active.size() == 1 ? active.getFirst().getCompanyId() : null;
            return new LoginResult(user.getId(), activeCompany);
        });
    }

    private void authenticate(User user, String password) {
        var now = clock.instant();
        if (attemptPolicy.isLocked(user, now)) {
            passwordChecker.spendTimeOnDummyHash(password);
            throw new InvalidCredentialsException();
        }
        var valid = user.canLogIn() && passwordChecker.matches(password, user.getPasswordHash());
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
}
