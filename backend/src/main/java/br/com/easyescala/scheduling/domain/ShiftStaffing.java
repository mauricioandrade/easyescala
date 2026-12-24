package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Who is on a shift on a day of the month, against the minimum coverage of that kind of day.
 */
public record ShiftStaffing(LocalDate date, UUID shiftId, int required, List<DayAssignment> scheduled) {

    /**
     * Every shift with a coverage requirement on every day of the month.
     */
    public static List<ShiftStaffing> of(ScheduleContext context) {
        return context.monthDates().stream()
                .flatMap(date -> context.setup().coverage().requirements().stream()
                        .map(requirement -> on(context, date, requirement)))
                .toList();
    }

    public int missing() {
        return Math.max(0, required - scheduled.size());
    }

    public List<LocalDateTime> breakTimes() {
        return scheduled.stream().map(DayAssignment::breakTime).filter(BreakTime::isPlaced).map(BreakTime::start)
                .distinct().sorted().toList();
    }

    public int workingAt(LocalDateTime time) {
        var onBreak = scheduled.stream().filter(day -> day.breakTime().covers(time)).count();
        return scheduled.size() - Math.toIntExact(onBreak);
    }

    private static ShiftStaffing on(ScheduleContext context, LocalDate date, CoverageRequirement requirement) {
        var scheduled = context.days().stream()
                .filter(day -> day.date().equals(date) && requirement.shiftId().equals(day.shiftId())).toList();
        return new ShiftStaffing(date, requirement.shiftId(),
                requirement.minimumOn(context.calendar().dayType(date)), scheduled);
    }
}
