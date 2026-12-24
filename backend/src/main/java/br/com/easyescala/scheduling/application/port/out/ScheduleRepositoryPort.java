package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleRepositoryPort {

    /**
     * The draft or published schedule of the month, never a superseded one.
     */
    Optional<MonthlySchedule> findCurrent(UUID companyId, UUID departmentId, YearMonth month);

    List<DayAssignment> findDays(UUID companyId, UUID scheduleId);

    /**
     * Days of the employees in the current schedules of any department, those of published schedules first.
     */
    List<ScheduledDay> findDaysOf(UUID companyId, EmployeesPeriod period);

    void create(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days);

    /**
     * Replaces every day of the employees found in the list, if the stored version still equals
     * {@code schedule.version()}, and returns the schedule with its new version.
     */
    MonthlySchedule replaceEmployees(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days);

    /**
     * Replaces only the days in the list, under the same version rule.
     */
    MonthlySchedule replaceDays(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days);

    /**
     * Stores the publication and a snapshot of the violations, under the same version rule.
     */
    MonthlySchedule publish(UUID companyId, MonthlySchedule published, List<Violation> violations);

    /**
     * Employees and an inclusive date range.
     */
    record EmployeesPeriod(Collection<UUID> employeeIds, LocalDate from, LocalDate to) {
    }

    record ScheduledDay(UUID departmentId, DayAssignment assignment) {
    }
}
