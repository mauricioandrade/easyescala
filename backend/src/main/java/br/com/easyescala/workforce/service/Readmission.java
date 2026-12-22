package br.com.easyescala.workforce.service;

import java.time.LocalDate;
import java.util.UUID;

public record Readmission(LocalDate admissionDate, UUID departmentId, long expectedVersion) {
}
