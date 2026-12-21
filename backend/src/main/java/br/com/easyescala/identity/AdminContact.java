package br.com.easyescala.identity;

import java.util.UUID;

public record AdminContact(UUID userId, String name, String email) {
}
