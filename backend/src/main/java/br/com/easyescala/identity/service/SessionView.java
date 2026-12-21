package br.com.easyescala.identity.service;

import br.com.easyescala.shared.tenant.Role;
import java.util.List;
import java.util.UUID;

public record SessionView(UserInfo user, List<MembershipInfo> memberships, UUID activeCompanyId) {

    public record UserInfo(UUID id, String name, String email, boolean platformAdmin) {
    }

    public record MembershipInfo(UUID companyId, String companyName, Role role) {
    }
}
