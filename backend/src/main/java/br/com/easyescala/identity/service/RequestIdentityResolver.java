package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.ManagerScopeRepository;
import br.com.easyescala.identity.data.Membership;
import br.com.easyescala.identity.data.MembershipRepository;
import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.identity.data.UserStatus;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RequestIdentityResolver {

    private final UserRepository users;
    private final MembershipRepository memberships;
    private final ManagerScopeRepository managerScopes;

    RequestIdentityResolver(UserRepository users, MembershipRepository memberships,
            ManagerScopeRepository managerScopes) {
        this.users = users;
        this.memberships = memberships;
        this.managerScopes = managerScopes;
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
                .map(membership -> new RequestIdentity(user.getId(), Optional.of(scopeOf(membership))));
    }

    private AccessScope scopeOf(Membership membership) {
        var departments = membership.getRole() == Role.MANAGER
                ? Set.copyOf(managerScopes.findDepartmentIds(membership.getId()))
                : Set.<UUID>of();
        return new AccessScope(membership.getUserId(), membership.getCompanyId(), membership.getRole(), departments);
    }
}
