package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleWeek;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Each worked holiday needs its own holiday day off in the same schedule week, unless the 12x36 already
 * compensates it.
 */
public final class HolidayCompensationRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.daysByEmployee().values().stream()
                .flatMap(days -> context.weeks().stream().flatMap(week -> check(context, week, days)))
                .toList();
    }

    private static Stream<Violation> check(ScheduleContext context, ScheduleWeek week, List<DayAssignment> days) {
        var inWeek = days.stream().filter(day -> week.contains(day.date())).toList();
        var daysOff = inWeek.stream().filter(day -> day.kind() == DayKind.HOLIDAY_OFF).count();
        return inWeek.stream().filter(day -> isOwedDayOff(context, day)).skip(daysOff)
                .filter(day -> context.isInMonth(day.date()))
                .map(day -> violation(context, week, day));
    }

    private static boolean isOwedDayOff(ScheduleContext context, DayAssignment day) {
        var compensated = context.staff().isTwelveByThirtySix(day.day())
                && context.rulesOn(day.date()).twelveByThirtySixHolidayCompensated();
        return day.isWork() && context.calendar().isHoliday(day.date()) && !compensated;
    }

    private static Violation violation(ScheduleContext context, ScheduleWeek week, DayAssignment day) {
        Map<String, Object> facts = Map.of(
                "holiday", day.date().toString(),
                "weekStart", week.start().toString(),
                "weekEnd", week.end().toString());
        return Violation.legalWarning(RuleCode.HOLIDAY_COMPENSATION, EmployeeDays.of(List.of(day)), facts)
                .sourcedFrom(context.rulesOn(day.date()));
    }
}
