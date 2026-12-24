package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleWeek;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Minimum days off in each schedule week. A day without a schedule counts as a day off, so a week cut by the month
 * is only reported when its known work days already leave too few.
 */
public final class WeeklyRestRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream().flatMap(days -> check(context, days)).toList();
    }

    private static Stream<Violation> check(ScheduleContext context, List<DayAssignment> workDays) {
        return context.weeks().stream().flatMap(week -> {
            var worked = workDays.stream().filter(day -> week.contains(day.date())).toList();
            var tooFew = context.concerns(worked) && restDays(worked) < minimum(context, week);
            return tooFew ? Stream.of(violation(context, week, worked)) : Stream.empty();
        });
    }

    private static int restDays(List<DayAssignment> worked) {
        return ScheduleWeek.DAYS - worked.size();
    }

    private static int minimum(ScheduleContext context, ScheduleWeek week) {
        return context.rulesAtEndOf(week).rest().minWeeklyRestDays();
    }

    private static Violation violation(ScheduleContext context, ScheduleWeek week, List<DayAssignment> worked) {
        Map<String, Object> facts = Map.of(
                "restDays", restDays(worked),
                "requiredRestDays", minimum(context, week),
                "weekStart", week.start().toString(),
                "weekEnd", week.end().toString());
        return Violation.legalWarning(RuleCode.WEEKLY_REST, EmployeeDays.of(worked), facts)
                .sourcedFrom(context.rulesAtEndOf(week));
    }
}
