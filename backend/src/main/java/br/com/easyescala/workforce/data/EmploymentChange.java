package br.com.easyescala.workforce.data;

import java.util.UUID;

public record EmploymentChange(UUID companyId, UUID employeeId) {
}
