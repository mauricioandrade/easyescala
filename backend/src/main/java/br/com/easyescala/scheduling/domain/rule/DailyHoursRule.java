package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.PlannedHours;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Maximum planned hours in a single work day, overtime included; the 12x36 has its own maximum. Days of an employee
 * with the same hours become a single violation.
 */
public final class DailyHoursRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.monthDays().stream().filter(DayAssignment::isWork)
                .collect(Collectors.groupingBy(DayAssignment::employeeId)).values().stream()
                .flatMap(days -> check(context, days)).toList();
    }

    private static Stream<Violation> check(ScheduleContext context, List<DayAssignment> days) {
        return days.stream().filter(day -> PlannedHours.worked(day).compareTo(limit(context, day)) > 0)
                .collect(Collectors.groupingBy(day -> facts(context, day))).entrySet().stream()
                .map(problem -> Violation.legalWarning(RuleCode.DAILY_HOURS, EmployeeDays.of(problem.getValue()),
                        problem.getKey()).sourcedFrom(context.rulesOn(problem.getValue().getLast().date())));
    }

    private static Duration limit(ScheduleContext context, DayAssignment day) {
        var daily = context.rulesOn(day.date()).daily();
        return context.staff().isTwelveByThirtySix(day.day()) ? daily.twelveByThirtySixLimit() : daily.limit();
    }

    private static Map<String, Object> facts(ScheduleContext context, DayAssignment day) {
        var workedMinutes = PlannedHours.worked(day).toMinutes();
        var limitMinutes = limit(context, day).toMinutes();
        return Map.of("workedMinutes", workedMinutes, "limitMinutes", limitMinutes,
                "excessMinutes", workedMinutes - limitMinutes);
    }
}
