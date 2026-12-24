package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A day of an employee.
 */
public record DayRef(UUID employeeId, LocalDate date) {
}
