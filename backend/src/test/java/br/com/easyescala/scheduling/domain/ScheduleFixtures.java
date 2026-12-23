package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;

public final class ScheduleFixtures {

    public static final YearMonth FEBRUARY_2027 = YearMonth.of(2027, 2);
    public static final UUID ANA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    public static final UUID BRUNO = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    public static final UUID MORNING = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    private ScheduleFixtures() {
    }

    public static EffectiveRules rules(Duration weeklyLimit, int minWeeklyRestDays) {
        var rest = new EffectiveRules.Rest(Duration.ofHours(11), 6, minWeeklyRestDays);
        var breaks = new EffectiveRules.Breaks(Duration.ofHours(6), Duration.ofHours(1), Duration.ofHours(2),
                Duration.ofHours(4), Duration.ofMinutes(15));
        var night = new EffectiveRules.Night(LocalTime.of(22, 0), LocalTime.of(5, 0), Duration.ofSeconds(3150));
        return new EffectiveRules(weeklyLimit, rest, breaks, new EffectiveRules.SundayOff(3, 4), night, true,
                Map.of("INTER_SHIFT_REST", "CLT art. 66", "WEEKLY_HOURS", "EC 141/2026"));
    }

    public static EffectiveRules rules2027() {
        return rules(Duration.ofHours(42), 2);
    }

    public static DayAssignment work(UUID employeeId, String date, String start, String end) {
        var day = LocalDate.parse(date);
        var times = new ShiftTimes(LocalTime.parse(start), LocalTime.parse(end));
        var segment = new WorkSegment(times.startOn(day), times.endOn(day));
        return DayAssignment.work(new DayRef(employeeId, day), MORNING, segment,
                new BreakTime(null, Duration.ofHours(1)));
    }

    public static DayAssignment off(UUID employeeId, String date, DayKind kind) {
        return DayAssignment.of(new DayRef(employeeId, LocalDate.parse(date)), kind);
    }

    public static DayRef day(UUID employeeId, String date) {
        return new DayRef(employeeId, LocalDate.parse(date));
    }
}
