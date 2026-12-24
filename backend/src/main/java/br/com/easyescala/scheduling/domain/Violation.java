package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/**
 * A problem of the schedule: computed on every change, never stored except in the publication snapshot.
 * Facts are the numbers the message shows; the text itself is written by the client.
 */
public record Violation(RuleCode code, Severity severity, UUID employeeId, List<LocalDate> dates,
        Map<String, Object> facts, String legalSource, boolean known) {

    public Violation {
        Objects.requireNonNull(code, "code is required");
        Objects.requireNonNull(severity, "severity is required");
        dates = dates.stream().distinct().sorted().toList();
        facts = Map.copyOf(facts);
    }

    public static Violation blocking(RuleCode code, DayRef day, Map<String, Object> facts) {
        return new Violation(code, Severity.BLOCKING, day.employeeId(), List.of(day.date()), facts, null, false);
    }

    public static Violation legalWarning(RuleCode code, EmployeeDays days, Map<String, Object> facts) {
        return new Violation(code, Severity.LEGAL_WARNING, days.employeeId(), days.dates(), facts, null, false);
    }

    /**
     * A problem of a day as a whole, not of one employee.
     */
    public static Violation advisory(RuleCode code, LocalDate date, Map<String, Object> facts) {
        return new Violation(code, Severity.ADVISORY, null, List.of(date), facts, null, false);
    }

    public Violation asAdvisory() {
        return new Violation(code, Severity.ADVISORY, employeeId, dates, facts, legalSource, known);
    }

    public Violation sourcedFrom(EffectiveRules rules) {
        return new Violation(code, severity, employeeId, dates, facts, rules.sourceOf(code), known);
    }

    public boolean concernsAny(Set<DayRef> days) {
        return dates.stream().anyMatch(date -> days.contains(new DayRef(employeeId, date)));
    }

    /**
     * Whether the other violation tells the same problem with more dates.
     */
    public boolean isPartOf(Violation other) {
        return code == other.code && Objects.equals(employeeId, other.employeeId)
                && other.dates.size() > dates.size() && other.dates.containsAll(dates);
    }

    public ViolationKey key() {
        var subject = employeeId == null ? new TreeMap<>(facts).toString() : employeeId.toString();
        return ViolationKey.of(code, subject, dates);
    }

    public Violation asKnown() {
        return new Violation(code, severity, employeeId, dates, facts, legalSource, true);
    }
}
