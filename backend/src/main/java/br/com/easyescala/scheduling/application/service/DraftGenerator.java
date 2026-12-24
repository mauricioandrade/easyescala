package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthStaff;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.StaffMember;
import br.com.easyescala.scheduling.domain.generator.BreakPlanner;
import br.com.easyescala.scheduling.domain.generator.CycleGenerator;
import br.com.easyescala.scheduling.domain.generator.EmployeePlan;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
class DraftGenerator {

    private final ShiftRepositoryPort shifts;

    DraftGenerator(ShiftRepositoryPort shifts) {
        this.shifts = shifts;
    }

    List<DayAssignment> generate(UUID companyId, ScheduleMonth month) {
        return generate(companyId, month, new Selection(month.staff().employeeIds(), List.of()));
    }

    /**
     * The days of the selected employees, with their breaks spread around those of the kept days.
     */
    List<DayAssignment> generate(UUID companyId, ScheduleMonth month, Selection selection) {
        var shiftsById = shiftsOf(companyId, month, selection);
        var generator = new CycleGenerator(shiftsById, month.calendar().holidays());
        var generated = month.staff().members().stream()
                .filter(member -> selection.employeeIds().contains(member.employeeId()))
                .flatMap(member -> generator.generate(planOf(month.staff(), member)).stream());
        var days = Stream.concat(selection.keptDays().stream(), generated).toList();
        return new BreakPlanner(shiftsById, month.staff().names()).plan(days).stream()
                .filter(day -> selection.employeeIds().contains(day.employeeId())).toList();
    }

    private Map<UUID, Shift> shiftsOf(UUID companyId, ScheduleMonth month, Selection selection) {
        var ids = Stream.concat(month.staff().patternShiftIds().stream(),
                selection.keptDays().stream().filter(DayAssignment::isWork).map(DayAssignment::shiftId))
                .collect(Collectors.toSet());
        return shifts.findByIds(companyId, ids).stream().collect(Collectors.toMap(Shift::id, Function.identity()));
    }

    private static EmployeePlan planOf(MonthStaff staff, StaffMember member) {
        return new EmployeePlan(member.employeeId(), member.daysIn(staff.month()),
                staff.assignmentsOf(member.employeeId()));
    }

    record Selection(Set<UUID> employeeIds, List<DayAssignment> keptDays) {
    }
}
