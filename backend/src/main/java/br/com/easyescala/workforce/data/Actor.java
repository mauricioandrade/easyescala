package br.com.easyescala.workforce.data;

import java.time.Instant;
import java.util.UUID;

public record Actor(UUID userId, Instant at) {
}
