package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.Clock;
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

    private static final String INSERT = "INSERT INTO monthly_schedules "
            + "(id, company_id, department_id, month, status, version_number, created_at, version) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String INCREMENT = "UPDATE monthly_schedules SET version = version + 1 "
            + "WHERE company_id = ? AND id = ? AND version = ?";
    private static final String PUBLISH = "UPDATE monthly_schedules SET status = 'PUBLISHED', published_at = ?, "
            + "published_by = ?, published_violations = CAST(? AS jsonb) WHERE company_id = ? AND id = ?";

    private final JdbcClient jdbcClient;
    private final DayAssignmentsJdbc dayAssignments;
    private final PublishedViolationsJson violationsJson;
    private final Clock clock;

    ScheduleJdbcAdapter(JdbcClient jdbcClient, DayAssignmentsJdbc dayAssignments,
            PublishedViolationsJson violationsJson, Clock clock) {
        this.jdbcClient = jdbcClient;
        this.dayAssignments = dayAssignments;
        this.violationsJson = violationsJson;
        this.clock = clock;
    }

    @Override
    public Optional<MonthlySchedule> findCurrent(UUID companyId, UUID departmentId, YearMonth month) {
        return jdbcClient.sql(MonthlyScheduleRow.SELECT).params(companyId, departmentId, month.atDay(1))
                .query((row, index) -> MonthlyScheduleRow.toSchedule(row)).optional();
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

    @Override
    public MonthlySchedule publish(UUID companyId, MonthlySchedule published, List<Violation> violations) {
        var saved = incrementVersion(companyId, published);
        var publication = published.publication();
        jdbcClient.sql(PUBLISH).params(publication.at().atOffset(ZoneOffset.UTC), publication.by(),
                violationsJson.write(violations), companyId, published.id()).update();
        return saved;
    }

    private MonthlySchedule incrementVersion(UUID companyId, MonthlySchedule schedule) {
        if (jdbcClient.sql(INCREMENT).params(companyId, schedule.id(), schedule.version()).update() == 0) {
            throw new OptimisticLockingFailureException("Schedule changed concurrently");
        }
        return schedule.withNextVersion();
    }
}
