package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.HolidayDaysPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class HolidayDaysJdbcAdapter implements HolidayDaysPort {

    private static final String DEPARTMENTS = "SELECT DISTINCT department_id FROM monthly_schedules "
            + "WHERE company_id = ? AND status <> 'SUPERSEDED'";
    private static final String ON_HOLIDAYS = DayAssignmentsJdbc.SELECT
            + "AND d.employee_id IN (:employeeIds) "
            + "AND (d.kind = 'HOLIDAY_OFF' OR d.kind = 'WORK' AND d.date IN (:dates)) "
            + "AND s.status <> 'SUPERSEDED' ORDER BY d.id, w.position";

    private final JdbcClient jdbcClient;

    HolidayDaysJdbcAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<ScheduledDay> findHolidayDays(UUID companyId, EmployeeDates holidays) {
        if (holidays.employeeIds().isEmpty() || holidays.dates().isEmpty()) {
            return List.of();
        }
        var rows = jdbcClient.sql(ON_HOLIDAYS).param("companyId", companyId)
                .param("employeeIds", holidays.employeeIds()).param("dates", holidays.dates())
                .query((row, index) -> DayAssignmentRow.of(row)).list();
        return DayAssignmentRow.toDays(rows);
    }

    @Override
    public Set<UUID> findScheduledDepartments(UUID companyId) {
        return Set.copyOf(jdbcClient.sql(DEPARTMENTS).param(companyId).query(UUID.class).list());
    }
}
