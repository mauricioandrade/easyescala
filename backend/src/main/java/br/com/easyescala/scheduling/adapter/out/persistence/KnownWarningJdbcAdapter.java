package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.KnownWarningRepositoryPort;
import br.com.easyescala.scheduling.domain.KnownWarning;
import br.com.easyescala.scheduling.domain.KnownWarningRecord;
import br.com.easyescala.scheduling.domain.RuleCode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class KnownWarningJdbcAdapter implements KnownWarningRepositoryPort {

    private static final String SELECT = "SELECT w.id, w.rule_code, w.reason, w.created_by, w.created_at, "
            + "array_agg(e.employee_id) AS employee_ids FROM known_warnings w "
            + "JOIN known_warning_employees e ON e.known_warning_id = w.id "
            + "WHERE w.company_id = ? AND w.revoked_at IS NULL GROUP BY w.id ORDER BY w.created_at DESC, w.id";
    private static final String INSERT = "INSERT INTO known_warnings "
            + "(id, company_id, rule_code, reason, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERT_EMPLOYEE = "INSERT INTO known_warning_employees "
            + "(known_warning_id, company_id, employee_id) VALUES (?, ?, ?)";
    private static final String REVOKE = "UPDATE known_warnings SET revoked_at = ?, revoked_by = ? "
            + "WHERE company_id = ? AND id = ? AND revoked_at IS NULL";

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    KnownWarningJdbcAdapter(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<KnownWarningRecord> findActive(UUID companyId) {
        return jdbcClient.sql(SELECT).param(companyId).query((row, index) -> toRecord(row)).list();
    }

    @Override
    public void add(UUID companyId, KnownWarningRecord added) {
        var warning = added.warning();
        jdbcClient.sql(INSERT).params(warning.id(), companyId, warning.code().name(), added.reason(),
                added.createdBy(), added.createdAt().atOffset(ZoneOffset.UTC)).update();
        jdbcTemplate.batchUpdate(INSERT_EMPLOYEE, warning.employeeIds().stream()
                .map(employeeId -> new Object[] {warning.id(), companyId, employeeId}).toList());
    }

    @Override
    public void revoke(UUID companyId, UUID id, Revocation revocation) {
        jdbcClient.sql(REVOKE).params(revocation.at().atOffset(ZoneOffset.UTC), revocation.by(), companyId, id)
                .update();
    }

    private static KnownWarningRecord toRecord(ResultSet row) throws SQLException {
        var employeeIds = Set.of((UUID[]) row.getArray("employee_ids").getArray());
        var warning = new KnownWarning(row.getObject("id", UUID.class), RuleCode.valueOf(row.getString("rule_code")),
                employeeIds);
        return new KnownWarningRecord(warning, row.getString("reason"), row.getObject("created_by", UUID.class),
                row.getTimestamp("created_at").toInstant());
    }
}
