package br.com.easyescala.scheduling.domain;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;

/**
 * Start times at which the short break (café) of a shift may be taken.
 */
public record BreakSlots(List<LocalTime> starts) {

    public static final int MAX_SLOTS = 12;
    private static final String TYPE = "invalid-break-slots";
    private static final String FIELD = "breakSlots";

    public BreakSlots {
        starts = starts.stream().map(time -> time.truncatedTo(ChronoUnit.MINUTES)).toList();
        if (starts.size() > MAX_SLOTS) {
            throw new ScheduleDataException(TYPE, FIELD, "Informe no máximo %d horários de café.".formatted(MAX_SLOTS));
        }
        if (new HashSet<>(starts).size() != starts.size()) {
            throw new ScheduleDataException(TYPE, FIELD, "Os horários de café não podem se repetir.");
        }
    }

    public static BreakSlots none() {
        return new BreakSlots(List.of());
    }

    void requireWithin(ShiftTimes times) {
        if (!starts.stream().allMatch(times::containsStrictly)) {
            throw new ScheduleDataException(TYPE, FIELD, "Os horários de café precisam estar dentro do turno.");
        }
    }
}
