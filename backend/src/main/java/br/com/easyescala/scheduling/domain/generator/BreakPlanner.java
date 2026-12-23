package br.com.easyescala.scheduling.domain.generator;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.Shift;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Spreads the breaks of each day and shift over the café slots: each person, by name, goes to the slot with fewest
 * people, the first one on a tie. Breaks that already have a start are kept and counted.
 */
public final class BreakPlanner {

    private final Map<UUID, Shift> shifts;
    private final Map<UUID, String> names;

    public BreakPlanner(Map<UUID, Shift> shifts, Map<UUID, String> employeeNames) {
        this.shifts = Map.copyOf(shifts);
        this.names = Map.copyOf(employeeNames);
    }

    public List<DayAssignment> plan(List<DayAssignment> days) {
        var planned = new ArrayList<>(days.stream().filter(day -> !day.isWork()).toList());
        days.stream().filter(DayAssignment::isWork)
                .collect(Collectors.groupingBy(day -> new ShiftDay(day.date(), day.shiftId()))).values()
                .forEach(sameShift -> planned.addAll(spread(sameShift)));
        planned.sort(Comparator.comparing(DayAssignment::date).thenComparing(this::nameOf));
        return planned;
    }

    private List<DayAssignment> spread(List<DayAssignment> sameShift) {
        var result = new ArrayList<>(sameShift.stream().filter(day -> day.breakTime().isPlaced()).toList());
        sameShift.stream().filter(day -> !day.breakTime().isPlaced())
                .sorted(Comparator.comparing(this::nameOf))
                .forEach(day -> result.add(place(day, result)));
        return result;
    }

    private DayAssignment place(DayAssignment day, List<DayAssignment> alreadyPlaced) {
        return slotsOf(day).stream()
                .min(Comparator.comparingLong(slot -> peopleAt(slot, alreadyPlaced)))
                .map(day::withBreakAt).orElse(day);
    }

    private List<LocalDateTime> slotsOf(DayAssignment day) {
        var segment = day.segments().getFirst();
        return shifts.get(day.shiftId()).definition().breakSlots().starts().stream()
                .map(slot -> day.date().atTime(slot))
                .map(slot -> slot.isBefore(segment.start()) ? slot.plusDays(1) : slot)
                .filter(slot -> slot.isAfter(segment.start()) && slot.isBefore(segment.end()))
                .toList();
    }

    private static long peopleAt(LocalDateTime slot, List<DayAssignment> placed) {
        return placed.stream().filter(day -> slot.equals(day.breakTime().start())).count();
    }

    private String nameOf(DayAssignment day) {
        return names.getOrDefault(day.employeeId(), "").toLowerCase() + day.employeeId();
    }

    private record ShiftDay(LocalDate date, UUID shiftId) {
    }
}
