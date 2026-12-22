package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.InvitationView;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record InvitationV1(UUID id, String name, String email, Role role, InvitationStatus status, Instant createdAt,
        Instant expiresAt, Set<UUID> departmentIds) {

    static InvitationV1 from(InvitationView view) {
        return new InvitationV1(view.id(), view.name(), view.email(), view.role(), view.status(), view.createdAt(),
                view.expiresAt(), view.departmentIds());
    }
}
