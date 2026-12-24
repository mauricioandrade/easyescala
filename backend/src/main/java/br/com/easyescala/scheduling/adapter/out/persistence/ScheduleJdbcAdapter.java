package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.MonthlySchedule.Publication;
import br.com.easyescala.scheduling.domain.ScheduleStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class ScheduleJdbcAdapter implements ScheduleRepositoryPort {

    private static final String SELECT = "SELECT id, department_id, month, status, version_number, published_at, "
            + "published_by, version FROM monthly_schedules "
            + "WHERE company_id = ? AND department_id = ? AND month = ? AND status <> 'SUPERSEDED'";
    private static final String INSERT = "INSERT INTO monthly_schedules "
            + "(id, company_id, department_id, month, status, version_number, created_at, version) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String INCREMENT = "UPDATE monthly_schedules SET version = version + 1 "
            + "WHERE company_id = ? AND id = ? AND version = ?";

    private final JdbcClient jdbcClient;
    private final DayAssignmentsJdbc dayAssignments;
    private final Clock clock;

    ScheduleJdbcAdapter(JdbcClient jdbcClient, DayAssignmentsJdbc dayAssignments, Clock clock) {
        this.jdbcClient = jdbcClient;
        this.dayAssignments = dayAssignments;
        this.clock = clock;
    }

    @Override
    public Optional<MonthlySchedule> findCurrent(UUID companyId, UUID departmentId, YearMonth month) {
        return jdbcClient.sql(SELECT).params(companyId, departmentId, month.atDay(1))
                .query((row, index) -> toSchedule(row)).optional();
    }

    @Override
    public List<DayAssignment> findDays(UUID companyId, UUID scheduleId) {
        return dayAssignments.findBySchedule(companyId, scheduleId);
    }

    @Override
    public List<ScheduledDay> findDaysOf(UUID companyId, EmployeesPeriod period) {
        return dayAssignments.findByEmployees(companyId, period);
    }

    @Override
    public void create(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days) {
        jdbcClient.sql(INSERT).params(schedule.id(), companyId, schedule.departmentId(), schedule.month().atDay(1),
                schedule.status().name(), schedule.versionNumber(), clock.instant().atOffset(ZoneOffset.UTC),
                schedule.version()).update();
        dayAssignments.insert(companyId, schedule.id(), days);
    }

    @Override
    public MonthlySchedule replaceEmployees(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days) {
        var saved = incrementVersion(companyId, schedule);
        var employeeIds = days.stream().map(DayAssignment::employeeId).collect(Collectors.toSet());
        dayAssignments.deleteEmployees(companyId, schedule.id(), employeeIds);
        dayAssignments.insert(companyId, schedule.id(), days);
        return saved;
    }

    @Override
    public MonthlySchedule replaceDays(UUID companyId, MonthlySchedule schedule, List<DayAssignment> days) {
        var saved = incrementVersion(companyId, schedule);
        dayAssignments.deleteDays(companyId, schedule.id(), days);
        dayAssignments.insert(companyId, schedule.id(), days);
        return saved;
    }

    private MonthlySchedule incrementVersion(UUID companyId, MonthlySchedule schedule) {
        if (jdbcClient.sql(INCREMENT).params(companyId, schedule.id(), schedule.version()).update() == 0) {
            throw new OptimisticLockingFailureException("Schedule changed concurrently");
        }
        return schedule.withNextVersion();
    }

    private static MonthlySchedule toSchedule(ResultSet row) throws SQLException {
        var publishedAt = row.getTimestamp("published_at");
        var publication = publishedAt == null ? null
                : new Publication(publishedAt.toInstant(), row.getObject("published_by", UUID.class));
        return new MonthlySchedule(row.getObject("id", UUID.class), row.getObject("department_id", UUID.class),
                YearMonth.from(row.getObject("month", LocalDate.class)),
                ScheduleStatus.valueOf(row.getString("status")), row.getInt("version_number"), publication,
                row.getLong("version"));
    }
}
