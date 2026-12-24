package br.com.easyescala.scheduling.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Days of the same employees kept in other schedules: those of the month in another department, and the first day of
 * the next month. The rules look at them, but they are not part of this schedule.
 */
public record ElsewhereDays(List<DayAssignment> month, List<DayAssignment> nextMonth) {

    public static final ElsewhereDays NONE = new ElsewhereDays(List.of(), List.of());

    public ElsewhereDays {
        month = List.copyOf(month);
        nextMonth = List.copyOf(nextMonth);
    }

    /**
     * The given days and those of the month in other departments, in date order.
     */
    Map<UUID, List<DayAssignment>> joinedByEmployee(List<DayAssignment> days, Predicate<DayAssignment> condition) {
        return Stream.concat(days.stream(), month.stream()).filter(condition)
                .sorted(Comparator.comparing(DayAssignment::date))
                .collect(Collectors.groupingBy(DayAssignment::employeeId));
    }
}
