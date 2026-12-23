package br.com.easyescala.workforce.service;

import java.time.LocalDate;
import java.util.UUID;

public record Posting(UUID id, UUID departmentId, LocalDate startDate) {
}
