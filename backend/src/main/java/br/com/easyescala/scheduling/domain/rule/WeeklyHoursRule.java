package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.PlannedHours;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleWeek;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Maximum planned hours in each schedule week. When the law changes within the week, each day counts for its own
 * limit.
 */
public final class WeeklyHoursRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream().flatMap(days -> check(context, days)).toList();
    }

    private static Stream<Violation> check(ScheduleContext context, List<DayAssignment> workDays) {
        return context.weeks().stream().flatMap(week -> {
            var worked = workDays.stream().filter(day -> week.contains(day.date())).toList();
            var exceeds = context.concerns(worked)
                    && PlannedHours.worked(worked).toMinutes() > limitMinutes(context, week);
            return exceeds ? Stream.of(violation(context, week, worked)) : Stream.empty();
        });
    }

    private static long limitMinutes(ScheduleContext context, ScheduleWeek week) {
        var known = week.dates().stream().filter(date -> !date.isAfter(context.lastDay())).toList();
        return WeeklyLimits.totalMinutes(context, known) / known.size();
    }

    private static Violation violation(ScheduleContext context, ScheduleWeek week, List<DayAssignment> worked) {
        var workedMinutes = PlannedHours.worked(worked).toMinutes();
        var limitMinutes = limitMinutes(context, week);
        Map<String, Object> facts = Map.of(
                "workedMinutes", workedMinutes,
                "limitMinutes", limitMinutes,
                "excessMinutes", workedMinutes - limitMinutes,
                "weekStart", week.start().toString(),
                "weekEnd", week.end().toString());
        return Violation.legalWarning(RuleCode.WEEKLY_HOURS, EmployeeDays.of(worked), facts)
                .sourcedFrom(context.rulesAtEndOf(week));
    }
}
