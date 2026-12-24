package br.com.easyescala.scheduling.domain;

import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/**
 * A new value for a day: a shift, with an optional break start, or a kind of day without work.
 */
public record DayChange(DayRef day, DayKind kind, UUID shiftId, LocalTime breakStart) {

    private static final String TYPE = "invalid-day-change";

    public DayChange {
        Objects.requireNonNull(day, "day is required");
        Objects.requireNonNull(kind, "kind is required");
        if (kind == DayKind.UNSET) {
            throw new ScheduleDataException(TYPE, "kind", "Escolha o que o funcionário tem no dia.");
        }
        if ((kind == DayKind.WORK) != (shiftId != null)) {
            throw new ScheduleDataException(TYPE, "shiftId", "Informe o turno só nos dias de trabalho.");
        }
        if (kind != DayKind.WORK && breakStart != null) {
            throw new ScheduleDataException(TYPE, "breakStart", "Informe o horário de café só nos dias de trabalho.");
        }
    }

    /**
     * True when the day already has the shift: its saved times are kept, even if the shift was redefined later.
     */
    public boolean keepsShiftOf(DayAssignment current) {
        return current.isWork() && current.shiftId().equals(shiftId);
    }

    /**
     * The day off or absence of this change.
     */
    public DayAssignment withoutWork() {
        return DayAssignment.of(day, kind);
    }

    /**
     * The work day with the break at the chosen time, or as it is when none was chosen.
     */
    public DayAssignment placeBreakOn(DayAssignment workDay) {
        if (breakStart == null) {
            return workDay;
        }
        return workDay.segments().getFirst().momentOf(breakStart).map(workDay::withBreakAt)
                .orElseThrow(() -> new ScheduleDataException(TYPE, "breakStart",
                        "O horário de café precisa estar dentro do turno."));
    }
}
