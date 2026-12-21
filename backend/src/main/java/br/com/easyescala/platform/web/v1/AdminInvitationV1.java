package br.com.easyescala.platform.web.v1;

import br.com.easyescala.identity.AdminInvitation;
import java.time.Instant;
import java.util.UUID;

public record AdminInvitationV1(UUID id, String name, String email, String status, Instant createdAt,
        Instant expiresAt) {

    static AdminInvitationV1 from(AdminInvitation invitation) {
        return new AdminInvitationV1(invitation.id(), invitation.name(), invitation.email(), invitation.status(),
                invitation.createdAt(), invitation.expiresAt());
    }
}
