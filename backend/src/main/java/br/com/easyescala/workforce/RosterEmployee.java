package br.com.easyescala.workforce;

import java.util.UUID;

/**
 * An employee the access scope can see, with the department they are in today.
 */
public record RosterEmployee(UUID employeeId, String name, UUID currentDepartmentId) {
}
