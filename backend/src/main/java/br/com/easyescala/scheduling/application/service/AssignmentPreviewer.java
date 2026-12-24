package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.DepartmentPort;
import br.com.easyescala.scheduling.application.port.out.HolidayPort;
import br.com.easyescala.scheduling.application.port.out.LaborRulesPort;
import br.com.easyescala.scheduling.application.port.out.SettingsRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import br.com.easyescala.scheduling.domain.ElsewhereDays;
import br.com.easyescala.scheduling.domain.LegalCalendar;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleSettings;
import br.com.easyescala.scheduling.domain.ScheduleSetup;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.StaffWindow;
import br.com.easyescala.scheduling.domain.generator.CycleGenerator;
import br.com.easyescala.scheduling.domain.generator.EmployeePlan;
import br.com.easyescala.scheduling.domain.preview.PreviewWindow;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
class AssignmentPreviewer {

    private final DepartmentPort departments;
    private final HolidayPort holidays;
    private final LaborRulesPort laborRules;
    private final SettingsRepositoryPort settings;
    private final ShiftRepositoryPort shifts;

    AssignmentPreviewer(DepartmentPort departments, HolidayPort holidays, LaborRulesPort laborRules,
            SettingsRepositoryPort settings, ShiftRepositoryPort shifts) {
        this.departments = departments;
        this.holidays = holidays;
        this.laborRules = laborRules;
        this.settings = settings;
        this.shifts = shifts;
    }

    /**
     * The first weeks of the assignment alone: what is scheduled before it is not considered.
     */
    ScheduleContext contextOf(UUID companyId, UUID departmentId, PatternAssignment assignment) {
        var window = new PreviewWindow(assignment.validity().from());
        var establishmentId = departments.establishmentsOf(companyId, List.of(departmentId)).get(departmentId);
        var calendar = new LegalCalendar(
                holidays.holidaysBetween(establishmentId, window.rulesFrom(), window.rulesTo()).keySet(),
                laborRules.rulesBetween(window.rulesFrom(), window.rulesTo()));
        var shiftsById = shiftsOf(companyId, assignment);
        var days = new CycleGenerator(shiftsById, calendar.holidays())
                .generate(new EmployeePlan(assignment.employeeId(), window.dates(), List.of(assignment)));
        var setup = new ScheduleSetup(settings.find(companyId).orElse(ScheduleSettings.DEFAULT), shiftsById,
                new DepartmentCoverage(departmentId, List.of()));
        return new ScheduleContext(YearMonth.from(window.start()), days, staffOf(assignment, window), calendar, setup,
                List.of(), Map.of(), ElsewhereDays.NONE);
    }

    private Map<UUID, Shift> shiftsOf(UUID companyId, PatternAssignment assignment) {
        var ids = Stream.concat(assignment.pattern().definition().shiftIds().stream(),
                assignment.overrideShiftIds().stream()).collect(Collectors.toSet());
        return shifts.findByIds(companyId, ids).stream().collect(Collectors.toMap(Shift::id, Function.identity()));
    }

    private static StaffWindow staffOf(PatternAssignment assignment, PreviewWindow window) {
        var dates = Set.copyOf(window.dates());
        var twelveByThirtySix = assignment.pattern().definition().twelveByThirtySix();
        return new StaffWindow(Map.of(assignment.employeeId(), dates),
                twelveByThirtySix ? Map.of(assignment.employeeId(), dates) : Map.of());
    }
}
