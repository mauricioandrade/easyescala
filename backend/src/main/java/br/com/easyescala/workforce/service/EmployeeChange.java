package br.com.easyescala.workforce.service;

import br.com.easyescala.workforce.data.EmployeeData;
import java.time.LocalDate;

public record EmployeeChange(EmployeeData data, LocalDate admissionDate, long expectedVersion) {
}
