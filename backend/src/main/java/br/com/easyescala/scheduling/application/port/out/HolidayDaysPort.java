package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface HolidayDaysPort {

    /**
     * In the current schedules of any department: holiday days off, and work on the given dates.
     */
    List<ScheduledDay> findHolidayDays(UUID companyId, EmployeeDates holidays);

    /**
     * Every department with a schedule.
     */
    Set<UUID> findScheduledDepartments(UUID companyId);

    record EmployeeDates(Collection<UUID> employeeIds, Collection<LocalDate> dates) {
    }
}
