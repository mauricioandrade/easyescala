package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Employees with at least one day in the department in the month, and the patterns assigned to each of them.
 */
public record MonthStaff(YearMonth month, List<StaffMember> members, Map<UUID, List<PatternAssignment>> assignments) {

    public MonthStaff {
        members = members.stream().filter(member -> !member.daysIn(month).isEmpty()).toList();
        assignments = Map.copyOf(assignments);
    }

    public Set<UUID> employeeIds() {
        return members.stream().map(StaffMember::employeeId).collect(Collectors.toSet());
    }

    public Map<UUID, String> names() {
        return members.stream().collect(Collectors.toMap(StaffMember::employeeId, StaffMember::name));
    }

    public List<PatternAssignment> assignmentsOf(UUID employeeId) {
        return assignments.getOrDefault(employeeId, List.of());
    }

    /**
     * The pattern in force on the last day of the employee in the month.
     */
    public Optional<String> patternNameOf(StaffMember member) {
        return assignmentOn(new DayRef(member.employeeId(), member.daysIn(month).getLast()))
                .map(assignment -> assignment.pattern().definition().name());
    }

    public Set<UUID> patternShiftIds() {
        return assignments.values().stream().flatMap(List::stream)
                .flatMap(assignment -> Stream.concat(assignment.pattern().definition().shiftIds().stream(),
                        assignment.overrideShiftIds().stream()))
                .collect(Collectors.toSet());
    }

    public StaffWindow window() {
        var allowed = members.stream()
                .collect(Collectors.toMap(StaffMember::employeeId, member -> Set.copyOf(member.days())));
        var twelveByThirtySix = members.stream()
                .collect(Collectors.toMap(StaffMember::employeeId, this::twelveByThirtySixDays));
        return new StaffWindow(allowed, twelveByThirtySix);
    }

    /**
     * One day per employee and allowed date of the month: the saved one, or an unset day. Saved days on which the
     * employee is no longer in the department are left out.
     */
    public List<DayAssignment> completeMonth(List<DayAssignment> saved) {
        var byDay = saved.stream().collect(Collectors.toMap(DayAssignment::day, Function.identity()));
        return members.stream()
                .flatMap(member -> member.daysIn(month).stream().map(date -> new DayRef(member.employeeId(), date)))
                .map(day -> byDay.getOrDefault(day, DayAssignment.of(day, DayKind.UNSET))).toList();
    }

    private Set<LocalDate> twelveByThirtySixDays(StaffMember member) {
        return member.days().stream()
                .filter(date -> assignmentOn(new DayRef(member.employeeId(), date))
                        .filter(assignment -> assignment.pattern().definition().twelveByThirtySix()).isPresent())
                .collect(Collectors.toSet());
    }

    private Optional<PatternAssignment> assignmentOn(DayRef day) {
        return assignmentsOf(day.employeeId()).stream().filter(item -> item.isValidOn(day.date())).findFirst();
    }
}
