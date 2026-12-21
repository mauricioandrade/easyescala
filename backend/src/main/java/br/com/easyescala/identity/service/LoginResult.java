package br.com.easyescala.identity.service;

import java.util.UUID;

public record LoginResult(UUID userId, UUID activeCompanyId) {
}
