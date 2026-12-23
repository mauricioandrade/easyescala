package br.com.easyescala.workforce.service;

import java.time.LocalDate;

public record EmploymentPeriod(LocalDate admissionDate, LocalDate dismissalDate) {

    boolean covers(LocalDate date) {
        return !admissionDate.isAfter(date) && (dismissalDate == null || !dismissalDate.isBefore(date));
    }
}
