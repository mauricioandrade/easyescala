package br.com.easyescala.identity.service;

import br.com.easyescala.shared.tenant.AccessScope;
import java.util.Optional;
import java.util.UUID;

public record RequestIdentity(UUID userId, Optional<AccessScope> scope) {
}
