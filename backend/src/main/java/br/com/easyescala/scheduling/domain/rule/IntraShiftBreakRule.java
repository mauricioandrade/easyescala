package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EffectiveRules.Breaks;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.PlannedHours;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Break within a shift, by the hours worked without it. Days of an employee with the same problem become a single
 * violation.
 */
public final class IntraShiftBreakRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.monthDays().stream().filter(DayAssignment::isWork)
                .collect(Collectors.groupingBy(DayAssignment::employeeId)).values().stream()
                .flatMap(days -> check(context, days)).toList();
    }

    private static Stream<Violation> check(ScheduleContext context, List<DayAssignment> days) {
        return days.stream().filter(day -> isOutsideLimits(context, day))
                .collect(Collectors.groupingBy(day -> facts(context, day))).entrySet().stream()
                .map(problem -> Violation.legalWarning(RuleCode.INTRA_SHIFT_BREAK, EmployeeDays.of(problem.getValue()),
                        problem.getKey()).sourcedFrom(context.rulesOn(problem.getValue().getLast().date())));
    }

    private static boolean isOutsideLimits(ScheduleContext context, DayAssignment day) {
        var breaks = context.rulesOn(day.date()).breaks();
        var length = day.breakTime().length();
        if (isLong(day, breaks)) {
            return length.compareTo(breaks.longMin()) < 0 || length.compareTo(breaks.longMax()) > 0;
        }
        return PlannedHours.worked(day).compareTo(breaks.shortThreshold()) > 0
                && length.compareTo(breaks.shortMin()) < 0;
    }

    private static boolean isLong(DayAssignment day, Breaks breaks) {
        return PlannedHours.worked(day).compareTo(breaks.longThreshold()) > 0;
    }

    private static Map<String, Object> facts(ScheduleContext context, DayAssignment day) {
        var breaks = context.rulesOn(day.date()).breaks();
        var facts = new HashMap<String, Object>();
        facts.put("workedMinutes", PlannedHours.worked(day).toMinutes());
        facts.put("breakMinutes", day.breakTime().length().toMinutes());
        facts.put("minBreakMinutes", (isLong(day, breaks) ? breaks.longMin() : breaks.shortMin()).toMinutes());
        if (isLong(day, breaks)) {
            facts.put("maxBreakMinutes", breaks.longMax().toMinutes());
        }
        return facts;
    }
}
