package br.com.easyescala.workforce.service;

import java.time.LocalDate;
import java.util.UUID;

public record Transfer(UUID departmentId, LocalDate startDate, long expectedVersion) {
}
