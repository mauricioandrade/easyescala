package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ScheduleFixtures {

    public static final YearMonth FEBRUARY_2027 = YearMonth.of(2027, 2);
    public static final UUID ANA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    public static final UUID BRUNO = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    public static final UUID CARLA = UUID.fromString("00000000-0000-0000-0000-00000000000c");
    public static final UUID MORNING = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    private ScheduleFixtures() {
    }

    public static EffectiveRules rules(Duration weeklyLimit, int minWeeklyRestDays) {
        var rest = new EffectiveRules.Rest(Duration.ofHours(11), 6, minWeeklyRestDays);
        var breaks = new EffectiveRules.Breaks(Duration.ofHours(6), Duration.ofHours(1), Duration.ofHours(2),
                Duration.ofHours(4), Duration.ofMinutes(15));
        var night = new EffectiveRules.Night(LocalTime.of(22, 0), LocalTime.of(5, 0), Duration.ofSeconds(3150));
        var daily = new EffectiveRules.Daily(Duration.ofHours(10), Duration.ofHours(12));
        return new EffectiveRules(weeklyLimit, daily, rest, breaks, new EffectiveRules.SundayOff(3, 4), night, true,
                Map.of("INTER_SHIFT_REST", "CLT art. 66", "WEEKLY_HOURS", "EC 141/2026"));
    }

    public static EffectiveRules lawOn(LocalDate date) {
        if (date.isBefore(LocalDate.of(2026, 12, 16))) {
            return rules(Duration.ofHours(44), 1);
        }
        return rules(Duration.ofHours(date.isBefore(LocalDate.of(2027, 12, 16)) ? 42 : 40), 2);
    }

    public static Map<LocalDate, EffectiveRules> lawsOf(YearMonth month) {
        return month.atDay(1).minusDays(ScheduleContext.PREVIOUS_DAYS).datesUntil(month.atEndOfMonth().plusDays(1))
                .collect(Collectors.toMap(date -> date, ScheduleFixtures::lawOn));
    }

    /**
     * One work day (M, 06:00-13:00) or day off (-) per character, from the given date on.
     */
    public static List<DayAssignment> days(UUID employeeId, String from, String pattern) {
        var start = LocalDate.parse(from);
        return IntStream.range(0, pattern.length()).mapToObj(index -> {
            var date = start.plusDays(index).toString();
            return pattern.charAt(index) == 'M' ? work(employeeId, date, "06:00", "13:00")
                    : off(employeeId, date, DayKind.REST);
        }).toList();
    }

    public static EffectiveRules rules2027() {
        return rules(Duration.ofHours(42), 2);
    }

    public static DayAssignment work(UUID employeeId, String date, String start, String end) {
        return withBreak(work(new DayRef(employeeId, LocalDate.parse(date)), start, end), 60);
    }

    public static DayAssignment work(DayRef day, String start, String end) {
        var times = new ShiftTimes(LocalTime.parse(start), LocalTime.parse(end));
        var segment = new WorkSegment(times.startOn(day.date()), times.endOn(day.date()));
        return DayAssignment.work(day, MORNING, segment, BreakTime.NONE);
    }

    public static DayAssignment withBreak(DayAssignment day, int minutes) {
        var breakTime = new BreakTime(null, Duration.ofMinutes(minutes));
        return new DayAssignment(day.day(), day.kind(), day.shiftId(), day.segments(), breakTime);
    }

    public static DayAssignment workWithBreakAt(UUID employeeId, String date, String breakStart) {
        var day = work(employeeId, date, "05:00", "13:00");
        var start = day.date().atTime(LocalTime.parse(breakStart));
        return new DayAssignment(day.day(), day.kind(), day.shiftId(), day.segments(),
                new BreakTime(start, Duration.ofHours(1)));
    }

    public static DayAssignment off(UUID employeeId, String date, DayKind kind) {
        return DayAssignment.of(new DayRef(employeeId, LocalDate.parse(date)), kind);
    }

    public static DayRef day(UUID employeeId, String date) {
        return new DayRef(employeeId, LocalDate.parse(date));
    }
}
