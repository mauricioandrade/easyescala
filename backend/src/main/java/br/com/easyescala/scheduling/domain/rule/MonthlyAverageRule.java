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

/**
 * Maximum weekly average of the month: hours of the month / (days of the month / 7), against the average of the
 * weekly limit of each day. Provisional formula, kept only in this class until the official text is checked.
 */
public final class MonthlyAverageRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream()
                .map(days -> days.stream().filter(day -> context.isInMonth(day.date())).toList())
                .filter(context::concerns)
                .filter(worked -> PlannedHours.worked(worked).toMinutes() > monthLimitMinutes(context))
                .map(worked -> violation(context, worked))
                .toList();
    }

    private static long monthLimitMinutes(ScheduleContext context) {
        return WeeklyLimits.totalMinutes(context, context.monthDates()) / ScheduleWeek.DAYS;
    }

    private static Violation violation(ScheduleContext context, List<DayAssignment> worked) {
        var daysInMonth = context.monthDates().size();
        var workedMinutes = PlannedHours.worked(worked).toMinutes();
        var limitMinutes = monthLimitMinutes(context);
        Map<String, Object> facts = Map.of(
                "workedMinutes", workedMinutes,
                "limitMinutes", limitMinutes,
                "excessMinutes", workedMinutes - limitMinutes,
                "averageWeeklyMinutes", workedMinutes * ScheduleWeek.DAYS / daysInMonth,
                "weeklyLimitMinutes", WeeklyLimits.totalMinutes(context, context.monthDates()) / daysInMonth);
        return Violation.legalWarning(RuleCode.MONTHLY_AVERAGE, EmployeeDays.of(worked), facts)
                .sourcedFrom(context.rulesOn(context.lastDay()));
    }
}
