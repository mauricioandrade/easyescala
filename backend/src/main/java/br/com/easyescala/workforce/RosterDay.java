package br.com.easyescala.workforce;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A day of an employee in a department.
 */
public record RosterDay(UUID employeeId, UUID departmentId, LocalDate date) {
}
