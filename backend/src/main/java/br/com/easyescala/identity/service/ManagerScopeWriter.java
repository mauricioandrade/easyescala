package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.ManagerScope;
import br.com.easyescala.identity.data.ManagerScope.Grant;
import br.com.easyescala.identity.data.ManagerScopeRepository;
import br.com.easyescala.identity.data.Membership;
import java.time.Clock;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ManagerScopeWriter {

    private final ManagerScopeRepository managerScopes;
    private final Clock clock;

    ManagerScopeWriter(ManagerScopeRepository managerScopes, Clock clock) {
        this.managerScopes = managerScopes;
        this.clock = clock;
    }

    void grant(Membership membership, Set<UUID> departmentIds, UUID grantedBy) {
        var grant = new Grant(grantedBy, clock.instant());
        managerScopes.saveAll(departmentIds.stream()
                .map(departmentId -> new ManagerScope(membership, departmentId, grant)).toList());
    }
}
