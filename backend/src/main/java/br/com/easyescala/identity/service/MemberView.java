package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.MembershipStatus;
import br.com.easyescala.shared.tenant.Role;
import java.util.UUID;

public record MemberView(UUID id, UUID userId, String name, String email, Role role, MembershipStatus status) {
}
