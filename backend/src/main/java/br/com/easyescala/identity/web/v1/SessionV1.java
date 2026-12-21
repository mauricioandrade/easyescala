package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.service.SessionView;
import br.com.easyescala.shared.tenant.Role;
import java.util.List;
import java.util.UUID;

public record SessionV1(UserV1 user, List<MembershipV1> memberships, UUID activeCompanyId) {

    static SessionV1 from(SessionView view) {
        var user = view.user();
        return new SessionV1(new UserV1(user.id(), user.name(), user.email(), user.platformAdmin()),
                view.memberships().stream()
                        .map(membership -> new MembershipV1(membership.companyId(), membership.companyName(),
                                membership.role()))
                        .toList(),
                view.activeCompanyId());
    }

    public record UserV1(UUID id, String name, String email, boolean platformAdmin) {
    }

    public record MembershipV1(UUID companyId, String companyName, Role role) {
    }
}
