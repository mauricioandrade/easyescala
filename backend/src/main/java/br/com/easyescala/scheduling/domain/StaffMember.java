package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * An employee of the department: the days they may be scheduled in it and why the other days are locked.
 */
public record StaffMember(UUID employeeId, String name, String jobTitle, List<LocalDate> days,
        Map<LocalDate, LockReason> lockedDays) {

    public StaffMember {
        days = List.copyOf(days);
        lockedDays = Map.copyOf(lockedDays);
    }

    public List<LocalDate> daysIn(YearMonth month) {
        return days.stream().filter(date -> YearMonth.from(date).equals(month)).toList();
    }
}
