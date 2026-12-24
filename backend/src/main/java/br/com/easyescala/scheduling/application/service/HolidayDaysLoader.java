package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.DepartmentPort;
import br.com.easyescala.scheduling.application.port.out.HolidayDaysPort;
import br.com.easyescala.scheduling.application.port.out.HolidayDaysPort.EmployeeDates;
import br.com.easyescala.scheduling.application.port.out.HolidayPort;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.domain.DayAssignment;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class HolidayDaysLoader {

    private static final int YEARS_AHEAD = 3;

    private final DepartmentPort departments;
    private final HolidayPort holidays;
    private final HolidayDaysPort schedules;
    private final RosterPort roster;
    private final Clock clock;

    HolidayDaysLoader(DepartmentPort departments, HolidayPort holidays, HolidayDaysPort schedules,
            RosterPort roster, Clock clock) {
        this.departments = departments;
        this.holidays = holidays;
        this.schedules = schedules;
        this.roster = roster;
        this.clock = clock;
    }

    /**
     * Holidays worked and holiday days off, each in the department the employee was in on that day.
     */
    List<DayAssignment> load(UUID companyId, Collection<UUID> employeeIds) {
        var holidaysByDepartment = holidaysByDepartment(companyId);
        var dates = holidaysByDepartment.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        var days = schedules.findHolidayDays(companyId, new EmployeeDates(employeeIds, dates)).stream()
                .filter(day -> !day.assignment().isWork()
                        || holidaysByDepartment.get(day.departmentId()).contains(day.assignment().date())).toList();
        return roster.keepPosted(days).stream().map(ScheduledDay::assignment).toList();
    }

    private Map<UUID, Set<LocalDate>> holidaysByDepartment(UUID companyId) {
        var establishments = departments.establishmentsOf(companyId, schedules.findScheduledDepartments(companyId));
        var until = LocalDate.now(clock).plusYears(YEARS_AHEAD);
        var byEstablishment = establishments.values().stream().distinct().collect(Collectors.toMap(id -> id,
                id -> holidays.holidaysBetween(id, LocalDate.EPOCH, until).keySet()));
        return establishments.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> byEstablishment.get(entry.getValue())));
    }
}
