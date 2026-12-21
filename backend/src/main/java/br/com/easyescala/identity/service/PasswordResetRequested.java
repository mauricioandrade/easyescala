package br.com.easyescala.identity.service;

import java.util.UUID;

public record PasswordResetRequested(UUID userId) {
}
