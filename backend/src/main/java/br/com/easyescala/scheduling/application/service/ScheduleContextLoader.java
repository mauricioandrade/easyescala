package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.CoverageRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.KnownWarningRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.EmployeesPeriod;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.application.port.out.SettingsRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DepartmentRef;
import br.com.easyescala.scheduling.domain.KnownWarningRecord;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.ScheduleSettings;
import br.com.easyescala.scheduling.domain.ScheduleSetup;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.StaffWindow;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
class ScheduleContextLoader {

    private final ScheduleRepositoryPort schedules;
    private final SettingsRepositoryPort settings;
    private final ShiftRepositoryPort shifts;
    private final CoverageRepositoryPort coverages;
    private final KnownWarningRepositoryPort knownWarnings;
    private final ElsewhereDaysLoader elsewhere;

    ScheduleContextLoader(ScheduleRepositoryPort schedules, SettingsRepositoryPort settings,
            ShiftRepositoryPort shifts, CoverageRepositoryPort coverages, KnownWarningRepositoryPort knownWarnings,
            ElsewhereDaysLoader elsewhere) {
        this.schedules = schedules;
        this.settings = settings;
        this.shifts = shifts;
        this.coverages = coverages;
        this.knownWarnings = knownWarnings;
        this.elsewhere = elsewhere;
    }

    ScheduleContext load(UUID companyId, ScheduleMonth month, List<DayAssignment> monthDays) {
        var window = month.staff().window();
        var days = Stream.concat(previousDays(companyId, month, window).stream(), monthDays.stream()).toList();
        return new ScheduleContext(month.month(), days, window, month.calendar(), setup(companyId, month),
                knownWarnings.findActive(companyId).stream().map(KnownWarningRecord::warning).toList(), Map.of(),
                elsewhere.load(companyId, month));
    }

    private Collection<DayAssignment> previousDays(UUID companyId, ScheduleMonth month, StaffWindow window) {
        var from = Collections.min(month.calendar().rules().keySet());
        var period = new EmployeesPeriod(month.staff().employeeIds(), from, month.month().atDay(1).minusDays(1));
        return schedules.findDaysOf(companyId, period).stream()
                .filter(day -> belongsToItsDepartment(day, month.department(), window))
                .map(ScheduledDay::assignment)
                .collect(Collectors.toMap(DayAssignment::day, Function.identity(), (first, second) -> first))
                .values();
    }

    private static boolean belongsToItsDepartment(ScheduledDay day, DepartmentRef department, StaffWindow window) {
        return day.departmentId().equals(department.id()) == window.isAllowed(day.assignment().day());
    }

    private ScheduleSetup setup(UUID companyId, ScheduleMonth month) {
        var allShifts = Stream.of(false, true)
                .flatMap(archived -> shifts.findByStatus(companyId, archived).stream())
                .collect(Collectors.toMap(Shift::id, Function.identity()));
        return new ScheduleSetup(settings.find(companyId).orElse(ScheduleSettings.DEFAULT), allShifts,
                coverages.find(companyId, month.department().id()));
    }
}
