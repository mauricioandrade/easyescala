package br.com.easyescala.workforce;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * An employee of a department, the days, sorted, on which they are in it with an active employment, and why they are
 * away on each of the other days of the period.
 */
public record RosterEntry(UUID employeeId, String name, String jobTitle, List<LocalDate> days,
        Map<LocalDate, AwayReason> awayDays) {

    public RosterEntry {
        days = List.copyOf(days);
        awayDays = Map.copyOf(awayDays);
    }
}
