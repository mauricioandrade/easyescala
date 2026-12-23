package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.AssignmentRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.PatternRepositoryPort;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import br.com.easyescala.scheduling.domain.Validity;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class AssignmentJdbcAdapter implements AssignmentRepositoryPort {

    private static final String SELECT = "SELECT id, employee_id, pattern_id, anchor_date, valid_from, valid_to "
            + "FROM pattern_assignments WHERE company_id = :companyId AND employee_id IN (:employeeIds) "
            + "ORDER BY valid_from DESC";
    private static final String DELETE_FROM = "DELETE FROM pattern_assignments "
            + "WHERE company_id = ? AND employee_id = ? AND valid_from >= ?";
    private static final String CLOSE = "UPDATE pattern_assignments SET valid_to = ? "
            + "WHERE company_id = ? AND employee_id = ? AND (valid_to IS NULL OR valid_to >= ?)";
    private static final String INSERT = "INSERT INTO pattern_assignments "
            + "(id, company_id, employee_id, pattern_id, anchor_date, valid_from, created_by, created_at) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private final JdbcClient jdbcClient;
    private final AssignmentOverridesJdbc overrides;
    private final PatternRepositoryPort patterns;
    private final Clock clock;

    AssignmentJdbcAdapter(JdbcClient jdbcClient, AssignmentOverridesJdbc overrides, PatternRepositoryPort patterns,
            Clock clock) {
        this.jdbcClient = jdbcClient;
        this.overrides = overrides;
        this.patterns = patterns;
        this.clock = clock;
    }

    @Override
    public List<PatternAssignment> findByEmployees(UUID companyId, Collection<UUID> employeeIds) {
        if (employeeIds.isEmpty()) {
            return List.of();
        }
        var rows = jdbcClient.sql(SELECT).param("companyId", companyId).param("employeeIds", employeeIds)
                .query(AssignmentRow.class).list();
        var patternIds = rows.stream().map(AssignmentRow::patternId).collect(Collectors.toSet());
        var patternsById = patterns.findByIds(companyId, patternIds).stream()
                .collect(Collectors.toMap(SchedulePattern::id, Function.identity()));
        var overridesById = overrides.findByAssignments(rows.stream().map(AssignmentRow::id).toList());
        return rows.stream().map(row -> new PatternAssignment(row.id(), row.employeeId(),
                patternsById.get(row.patternId()), row.anchorDate(), new Validity(row.validFrom(), row.validTo()),
                overridesById.getOrDefault(row.id(), List.of()))).toList();
    }

    @Override
    public void endBefore(EmployeeRef employee, LocalDate date) {
        jdbcClient.sql(DELETE_FROM).params(employee.companyId(), employee.employeeId(), date).update();
        jdbcClient.sql(CLOSE).params(date.minusDays(1), employee.companyId(), employee.employeeId(), date).update();
    }

    @Override
    public void add(AccessScope scope, PatternAssignment assignment) {
        var companyId = scope.requireCompanyId();
        jdbcClient.sql(INSERT).params(assignment.id(), companyId, assignment.employeeId(), assignment.pattern().id(),
                assignment.anchor(), assignment.validity().from(), scope.userId(),
                clock.instant().atOffset(ZoneOffset.UTC)).update();
        overrides.insert(companyId, assignment);
    }

    private record AssignmentRow(UUID id, UUID employeeId, UUID patternId, LocalDate anchorDate, LocalDate validFrom,
            LocalDate validTo) {
    }
}
