package br.com.easyescala.identity;

import br.com.easyescala.shared.tenant.Role;
import java.util.Set;
import java.util.UUID;

public record NewInvitation(UUID companyId, String name, String email, Role role, Set<UUID> departmentIds) {

    public NewInvitation {
        departmentIds = departmentIds == null ? Set.of() : Set.copyOf(departmentIds);
    }

    public NewInvitation(UUID companyId, String name, String email, Role role) {
        this(companyId, name, email, role, Set.of());
    }
}
