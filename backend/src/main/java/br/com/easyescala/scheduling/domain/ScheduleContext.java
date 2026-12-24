package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Everything the rules look at: the month of a department, the days of its employees (with the
 * {@value #PREVIOUS_DAYS} days before the month, in any department) and those they have in other schedules, the legal
 * calendar, the setup, the known warnings and, while editing, the kind each changed day had before. A problem concerns
 * the schedule when one of its days is of this month and department.
 */
public record ScheduleContext(YearMonth month, List<DayAssignment> days, StaffWindow staff, LegalCalendar calendar,
        ScheduleSetup setup, List<KnownWarning> knownWarnings, Map<DayRef, DayKind> priorKinds,
        ElsewhereDays elsewhere) {

    public static final int PREVIOUS_DAYS = 6;

    public ScheduleContext {
        days = days.stream().sorted(Comparator.comparing(DayAssignment::date)).toList();
        knownWarnings = List.copyOf(knownWarnings);
        priorKinds = Map.copyOf(priorKinds);
    }

    public ScheduleContext withPriorKinds(Map<DayRef, DayKind> kinds) {
        return new ScheduleContext(month, days, staff, calendar, setup, knownWarnings, kinds, elsewhere);
    }

    /**
     * The same schedule seen from another month, without the days after it.
     */
    public ScheduleContext movedTo(YearMonth other) {
        var known = days.stream().filter(day -> !day.date().isAfter(other.atEndOfMonth())).toList();
        return new ScheduleContext(other, known, staff, calendar, setup, knownWarnings, priorKinds, elsewhere);
    }

    public LocalDate firstDay() {
        return month.atDay(1);
    }

    public LocalDate lastDay() {
        return month.atEndOfMonth();
    }

    public List<LocalDate> monthDates() {
        return firstDay().datesUntil(lastDay().plusDays(1)).toList();
    }

    public boolean isInMonth(LocalDate date) {
        return YearMonth.from(date).equals(month);
    }

    public List<DayAssignment> monthDays() {
        return days.stream().filter(day -> isInMonth(day.date())).toList();
    }

    /**
     * Weeks with at least one day in the month. The first and the last may start before or end after it.
     */
    public List<ScheduleWeek> weeks() {
        var first = ScheduleWeek.of(firstDay(), setup.settings().weekStart());
        return Stream.iterate(first, week -> !week.start().isAfter(lastDay()), ScheduleWeek::next).toList();
    }

    public Map<UUID, List<DayAssignment>> workDaysByEmployee() {
        return elsewhere.joinedByEmployee(days, DayAssignment::isWork);
    }

    public Map<UUID, List<DayAssignment>> daysByEmployee() {
        return elsewhere.joinedByEmployee(days, day -> true);
    }

    public boolean concerns(List<DayAssignment> problem) {
        return problem.stream().anyMatch(this::isOwn);
    }

    public boolean isOwn(DayAssignment day) {
        return isInMonth(day.date()) && !elsewhere.month().contains(day);
    }

    public Optional<DayKind> priorKind(DayRef day) {
        return Optional.ofNullable(priorKinds.get(day));
    }

    public EffectiveRules rulesOn(LocalDate date) {
        return calendar.rulesOn(date);
    }

    /**
     * Rules on the last day of the week, or on the last day of the month when the week goes beyond it.
     */
    public EffectiveRules rulesAtEndOf(ScheduleWeek week) {
        return rulesOn(week.end().isAfter(lastDay()) ? lastDay() : week.end());
    }
}
