package br.com.easyescala.identity;

import br.com.easyescala.identity.data.Invitation;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record InvitationView(UUID id, String name, String email, Role role, InvitationStatus status, Instant createdAt,
        Instant expiresAt, Set<UUID> departmentIds) {

    static InvitationView from(Invitation invitation, Instant now) {
        return new InvitationView(invitation.getId(), invitation.getName(), invitation.getEmail(), invitation.getRole(),
                invitation.effectiveStatus(now), invitation.getCreatedAt(), invitation.getTokenExpiresAt(),
                invitation.getDepartmentIds());
    }
}
