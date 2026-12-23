package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * One day of an employee in a schedule. A work day has a shift and at least one segment; other days have none.
 */
public record DayAssignment(DayRef day, DayKind kind, UUID shiftId, List<WorkSegment> segments, BreakTime breakTime) {

    public DayAssignment {
        Objects.requireNonNull(day, "day is required");
        Objects.requireNonNull(kind, "kind is required");
        segments = List.copyOf(segments);
        breakTime = breakTime == null ? BreakTime.NONE : breakTime;
        if ((kind == DayKind.WORK) != (shiftId != null && !segments.isEmpty())) {
            throw new IllegalArgumentException("A work day needs a shift and segments; other days have neither");
        }
    }

    public static DayAssignment of(DayRef day, DayKind kind) {
        return new DayAssignment(day, kind, null, List.of(), BreakTime.NONE);
    }

    public static DayAssignment work(DayRef day, UUID shiftId, WorkSegment segment, BreakTime breakTime) {
        return new DayAssignment(day, DayKind.WORK, shiftId, List.of(segment), breakTime);
    }

    public DayAssignment withBreakAt(LocalDateTime start) {
        return new DayAssignment(day, kind, shiftId, segments, new BreakTime(start, breakTime.length()));
    }

    public UUID employeeId() {
        return day.employeeId();
    }

    public LocalDate date() {
        return day.date();
    }

    public boolean isWork() {
        return kind == DayKind.WORK;
    }
}
