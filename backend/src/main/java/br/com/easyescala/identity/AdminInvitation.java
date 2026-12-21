package br.com.easyescala.identity;

import java.time.Instant;
import java.util.UUID;

/**
 * The first invitation of a company, as seen by the platform. {@code status} is the effective status name
 * (PENDING, ACCEPTED, EXPIRED or REVOKED).
 */
public record AdminInvitation(UUID id, String name, String email, String status, Instant createdAt,
        Instant expiresAt) {

    static AdminInvitation from(InvitationView view) {
        return new AdminInvitation(view.id(), view.name(), view.email(), view.status().name(), view.createdAt(),
                view.expiresAt());
    }
}
