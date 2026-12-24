package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Days on which each employee is in the department with an active employment, and days on which they follow
 * a 12x36 pattern.
 */
public record StaffWindow(Map<UUID, Set<LocalDate>> allowedDays, Map<UUID, Set<LocalDate>> twelveByThirtySixDays) {

    public StaffWindow {
        allowedDays = Map.copyOf(allowedDays);
        twelveByThirtySixDays = Map.copyOf(twelveByThirtySixDays);
    }

    public Set<UUID> employees() {
        return allowedDays.keySet();
    }

    public boolean isAllowed(DayRef day) {
        return allowedDays.getOrDefault(day.employeeId(), Set.of()).contains(day.date());
    }

    public boolean isTwelveByThirtySix(DayRef day) {
        return twelveByThirtySixDays.getOrDefault(day.employeeId(), Set.of()).contains(day.date());
    }
}
