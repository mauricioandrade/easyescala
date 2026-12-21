package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.identity.service.MemberView;
import br.com.easyescala.shared.tenant.Role;
import java.util.UUID;

public record MemberV1(UUID id, UUID userId, String name, String email, Role role, MembershipStatus status) {

    static MemberV1 from(MemberView view) {
        return new MemberV1(view.id(), view.userId(), view.name(), view.email(), view.role(), view.status());
    }
}
