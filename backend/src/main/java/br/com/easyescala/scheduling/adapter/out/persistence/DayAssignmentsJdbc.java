package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.EmployeesPeriod;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.domain.DayAssignment;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class DayAssignmentsJdbc {

    private static final String SELECT = "SELECT d.id, s.department_id, d.employee_id, d.date, d.kind, d.shift_id, "
            + "d.break_start, d.break_minutes, w.start_at, w.end_at FROM day_assignments d "
            + "JOIN monthly_schedules s ON s.id = d.schedule_id "
            + "LEFT JOIN work_segments w ON w.day_assignment_id = d.id WHERE d.company_id = :companyId ";
    private static final String BY_SCHEDULE = SELECT + "AND d.schedule_id = :scheduleId ORDER BY d.id, w.position";
    private static final String BY_EMPLOYEES = SELECT + "AND d.employee_id IN (:employeeIds) "
            + "AND d.date BETWEEN :from AND :to AND s.status <> 'SUPERSEDED' "
            + "ORDER BY s.published_at NULLS LAST, d.id, w.position";
    private static final String DELETE = "DELETE FROM day_assignments "
            + "WHERE company_id = :companyId AND schedule_id = :scheduleId AND employee_id IN (:employeeIds)";
    private static final String DELETE_DAY = "DELETE FROM day_assignments "
            + "WHERE company_id = ? AND schedule_id = ? AND employee_id = ? AND date = ?";
    private static final String INSERT_DAY = "INSERT INTO day_assignments (id, company_id, schedule_id, employee_id, "
            + "date, kind, shift_id, break_start, break_minutes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_SEGMENT = "INSERT INTO work_segments "
            + "(day_assignment_id, company_id, position, start_at, end_at) VALUES (?, ?, ?, ?, ?)";

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    DayAssignmentsJdbc(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    List<DayAssignment> findBySchedule(UUID companyId, UUID scheduleId) {
        var rows = jdbcClient.sql(BY_SCHEDULE).param("companyId", companyId).param("scheduleId", scheduleId)
                .query((row, index) -> DayAssignmentRow.of(row)).list();
        return DayAssignmentRow.toDays(rows).stream().map(ScheduledDay::assignment).toList();
    }

    List<ScheduledDay> findByEmployees(UUID companyId, EmployeesPeriod period) {
        if (period.employeeIds().isEmpty()) {
            return List.of();
        }
        var rows = jdbcClient.sql(BY_EMPLOYEES).param("companyId", companyId)
                .param("employeeIds", period.employeeIds()).param("from", period.from()).param("to", period.to())
                .query((row, index) -> DayAssignmentRow.of(row)).list();
        return DayAssignmentRow.toDays(rows);
    }

    void deleteEmployees(UUID companyId, UUID scheduleId, Collection<UUID> employeeIds) {
        jdbcClient.sql(DELETE).param("companyId", companyId).param("scheduleId", scheduleId)
                .param("employeeIds", employeeIds).update();
    }

    void deleteDays(UUID companyId, UUID scheduleId, List<DayAssignment> days) {
        jdbcTemplate.batchUpdate(DELETE_DAY, days.stream()
                .map(day -> new Object[] {companyId, scheduleId, day.employeeId(), day.date()}).toList());
    }

    void insert(UUID companyId, UUID scheduleId, List<DayAssignment> days) {
        var dayRows = new ArrayList<Object[]>();
        var segmentRows = new ArrayList<Object[]>();
        for (var day : days) {
            var id = UUID.randomUUID();
            dayRows.add(new Object[] {id, companyId, scheduleId, day.employeeId(), day.date(), day.kind().name(),
                day.shiftId(), day.breakTime().start(), breakMinutes(day)});
            for (var position = 0; position < day.segments().size(); position++) {
                var segment = day.segments().get(position);
                segmentRows.add(new Object[] {id, companyId, position, segment.start(), segment.end()});
            }
        }
        jdbcTemplate.batchUpdate(INSERT_DAY, dayRows);
        jdbcTemplate.batchUpdate(INSERT_SEGMENT, segmentRows);
    }

    private static Long breakMinutes(DayAssignment day) {
        return day.isWork() ? day.breakTime().length().toMinutes() : null;
    }
}
