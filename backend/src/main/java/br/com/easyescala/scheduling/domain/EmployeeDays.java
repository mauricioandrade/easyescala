package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Days of one employee that a violation is about.
 */
public record EmployeeDays(UUID employeeId, List<LocalDate> dates) {

    public static EmployeeDays of(List<DayAssignment> days) {
        return new EmployeeDays(days.getFirst().employeeId(), days.stream().map(DayAssignment::date).toList());
    }
}
