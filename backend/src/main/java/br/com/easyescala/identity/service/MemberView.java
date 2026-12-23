package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.shared.tenant.Role;
import java.util.List;
import java.util.UUID;

public record MemberView(UUID id, UUID userId, String name, String email, Role role, MembershipStatus status,
        List<DepartmentRef> departments) {

    public record DepartmentRef(UUID id, String name) {
    }
}
