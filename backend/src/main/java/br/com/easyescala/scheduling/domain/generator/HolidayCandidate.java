package br.com.easyescala.scheduling.domain.generator;

import java.util.Objects;
import java.util.UUID;

/**
 * Someone who may work on a holiday, with how many they worked in the year and whether they worked the last one.
 */
public record HolidayCandidate(UUID employeeId, String name, int workedInYear, boolean workedLast) {

    public HolidayCandidate {
        Objects.requireNonNull(employeeId, "employeeId is required");
        Objects.requireNonNull(name, "name is required");
    }
}
