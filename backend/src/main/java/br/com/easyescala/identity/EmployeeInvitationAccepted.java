package br.com.easyescala.identity;

import java.util.UUID;

/**
 * Published inside the acceptance transaction when an employee invitation is accepted, so that the employee record
 * can be linked to the user. Listeners run synchronously: an exception rolls the acceptance back.
 */
public record EmployeeInvitationAccepted(UUID companyId, UUID employeeId, UUID userId) {
}
