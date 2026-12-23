package br.com.easyescala.workforce.service;

import br.com.easyescala.workforce.data.EmployeeData;
import java.time.LocalDate;
import java.util.UUID;

public record NewEmployee(EmployeeData data, LocalDate admissionDate, UUID departmentId, boolean sendInvitation) {
}
