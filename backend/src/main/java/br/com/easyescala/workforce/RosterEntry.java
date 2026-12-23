package br.com.easyescala.workforce;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * An employee of a department and the days, sorted, on which they are in it with an active employment.
 */
public record RosterEntry(UUID employeeId, String name, String jobTitle, List<LocalDate> days) {

    public RosterEntry {
        days = List.copyOf(days);
    }
}
