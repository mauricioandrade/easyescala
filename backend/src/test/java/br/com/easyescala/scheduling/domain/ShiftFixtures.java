package br.com.easyescala.scheduling.domain;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ShiftFixtures {

    public static final UUID AFTERNOON = UUID.fromString("00000000-0000-0000-0000-0000000000a2");
    public static final Shift MORNING_SHIFT = shift(MORNING, times("05:00", "13:00"), times("06:00", "13:00"),
            "08:00", "09:00", "10:00");
    public static final Shift AFTERNOON_SHIFT = shift(AFTERNOON, times("13:00", "21:00"), null,
            "14:00", "15:00", "16:00");
    public static final Map<UUID, Shift> SHIFTS = Map.of(MORNING, MORNING_SHIFT, AFTERNOON, AFTERNOON_SHIFT);

    private ShiftFixtures() {
    }

    public static Shift shift(UUID id, ShiftTimes regular, ShiftTimes sunday, String... slots) {
        var breakSlots = new BreakSlots(Arrays.stream(slots).map(LocalTime::parse).toList());
        var definition = new ShiftDefinition("T", "Turno", regular, sunday, Duration.ofHours(1), breakSlots);
        return new Shift(id, definition, null, 0);
    }

    public static ShiftTimes times(String start, String end) {
        return new ShiftTimes(LocalTime.parse(start), LocalTime.parse(end));
    }

    public static List<LocalDate> dates(String from, String to) {
        return LocalDate.parse(from).datesUntil(LocalDate.parse(to).plusDays(1)).toList();
    }

    /**
     * A pattern with one M (morning), T (afternoon) or - (rest) per day.
     */
    public static SchedulePattern pattern(String days) {
        List<PatternPosition> positions = Arrays.stream(days.split("")).map(ShiftFixtures::position).toList();
        return SchedulePattern.create(new PatternDefinition("Frentistas", false, positions));
    }

    private static PatternPosition position(String day) {
        return switch (day) {
            case "M" -> new PatternPosition(MORNING);
            case "T" -> new PatternPosition(AFTERNOON);
            default -> PatternPosition.rest();
        };
    }
}
