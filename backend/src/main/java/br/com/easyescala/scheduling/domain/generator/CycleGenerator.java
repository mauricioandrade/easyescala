package br.com.easyescala.scheduling.domain.generator;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayRef;
import br.com.easyescala.scheduling.domain.DayType;
import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.Shift;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Turns the patterns of an employee into the days of a draft. A day without a valid assignment stays unset.
 */
public final class CycleGenerator {

    private final Map<UUID, Shift> shifts;
    private final Set<LocalDate> holidays;

    public CycleGenerator(Map<UUID, Shift> shifts, Set<LocalDate> holidays) {
        this.shifts = Map.copyOf(shifts);
        this.holidays = Set.copyOf(holidays);
    }

    public List<DayAssignment> generate(EmployeePlan plan) {
        return plan.allowedDays().stream().map(date -> dayOf(plan, date)).toList();
    }

    private DayAssignment dayOf(EmployeePlan plan, LocalDate date) {
        var day = new DayRef(plan.employeeId(), date);
        return plan.assignments().stream().filter(assignment -> assignment.isValidOn(date)).findFirst()
                .map(assignment -> dayAt(day, assignment.positionOn(date)))
                .orElseGet(() -> DayAssignment.of(day, DayKind.UNSET));
    }

    private DayAssignment dayAt(DayRef day, PatternPosition position) {
        return position.isRest() ? DayAssignment.of(day, DayKind.REST) : workDay(day, position.shiftId());
    }

    private DayAssignment workDay(DayRef day, UUID shiftId) {
        var shift = shifts.get(shiftId);
        if (shift == null) {
            throw new IllegalStateException("Shift of the pattern was not loaded: " + shiftId);
        }
        return shift.workOn(day, DayType.of(day.date(), holidays));
    }
}
