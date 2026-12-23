package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    public Violation sourcedFrom(EffectiveRules rules) {
        return new Violation(code, severity, employeeId, dates, facts, rules.sourceOf(code), known);
    }

    public ViolationKey key() {
        return ViolationKey.of(code, employeeId, dates);
    }

    public Violation asKnown() {
        return new Violation(code, severity, employeeId, dates, facts, legalSource, true);
    }
}
