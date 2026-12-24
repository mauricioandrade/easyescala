package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayChange;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayRef;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.generator.BreakPlanner;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
class DayEditor {

    private final ActiveShifts activeShifts;
    private final ShiftRepositoryPort shifts;

    DayEditor(ActiveShifts activeShifts, ShiftRepositoryPort shifts) {
        this.activeShifts = activeShifts;
        this.shifts = shifts;
    }

    /**
     * The changed days only. A new work day without a chosen break goes to the café slot with fewest people.
     */
    List<DayAssignment> apply(Draft draft, List<DayChange> changes) {
        var current = draft.days().stream().collect(Collectors.toMap(DayAssignment::day, Function.identity()));
        requireActiveShifts(draft.companyId(), current, changes);
        var shiftsById = shiftsOf(draft, changes);
        var edited = changes.stream().map(change -> change.keepsShiftOf(current.get(change.day()))
                        ? change.placeBreakOn(current.get(change.day())) : replace(change, draft.month(), shiftsById))
                .collect(Collectors.toMap(DayAssignment::day, Function.identity()));
        var days = draft.days().stream().map(day -> edited.getOrDefault(day.day(), day)).toList();
        return new BreakPlanner(shiftsById, draft.month().staff().names()).plan(days).stream()
                .filter(day -> edited.containsKey(day.day())).toList();
    }

    private static DayAssignment replace(DayChange change, ScheduleMonth month, Map<UUID, Shift> shifts) {
        if (change.kind() != DayKind.WORK) {
            return change.withoutWork();
        }
        var dayType = month.calendar().dayType(change.day().date());
        return change.placeBreakOn(shifts.get(change.shiftId()).workOn(change.day(), dayType));
    }

    private void requireActiveShifts(UUID companyId, Map<DayRef, DayAssignment> current, List<DayChange> changes) {
        activeShifts.requireActive(companyId, changes.stream().filter(change -> change.kind() == DayKind.WORK)
                .filter(change -> !change.keepsShiftOf(current.get(change.day())))
                .map(DayChange::shiftId).collect(Collectors.toSet()));
    }

    private Map<UUID, Shift> shiftsOf(Draft draft, List<DayChange> changes) {
        var ids = Stream.concat(draft.days().stream().filter(DayAssignment::isWork).map(DayAssignment::shiftId),
                changes.stream().filter(change -> change.kind() == DayKind.WORK).map(DayChange::shiftId))
                .collect(Collectors.toSet());
        return shifts.findByIds(draft.companyId(), ids).stream()
                .collect(Collectors.toMap(Shift::id, Function.identity()));
    }

    record Draft(UUID companyId, ScheduleMonth month, List<DayAssignment> days) {
    }
}
