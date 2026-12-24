package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

/**
 * Planned hours of an employee: each schedule week that touches the month, in any department, and the month of this
 * schedule, with its night time in reduced night hours.
 */
public record PlannedTotals(List<WeekTotal> weeks, Duration month, Duration night) {

    public static PlannedTotals of(ScheduleContext context, List<DayAssignment> employeeDays) {
        var monthDays = employeeDays.stream().filter(day -> context.isOwn(day)).toList();
        var weeks = context.weeks().stream().map(week -> totalOf(week, employeeDays)).toList();
        var night = monthDays.stream().map(day -> reducedNight(context, day)).reduce(Duration.ZERO, Duration::plus);
        return new PlannedTotals(weeks, PlannedHours.worked(monthDays), night);
    }

    private static WeekTotal totalOf(ScheduleWeek week, List<DayAssignment> days) {
        var inWeek = days.stream().filter(day -> week.contains(day.date())).toList();
        return new WeekTotal(week.start(), PlannedHours.worked(inWeek));
    }

    private static Duration reducedNight(ScheduleContext context, DayAssignment day) {
        var night = context.rulesOn(day.date()).night();
        return PlannedHours.reducedNight(PlannedHours.night(day, night), night);
    }

    public record WeekTotal(LocalDate start, Duration worked) {
    }
}
