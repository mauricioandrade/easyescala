package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.CoverageRepositoryPort;
import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class CoverageJdbcAdapter implements CoverageRepositoryPort {

    private static final String SELECT = "SELECT shift_id, weekday, saturday, sunday, holiday "
            + "FROM coverage_requirements WHERE company_id = ? AND department_id = ?";
    private static final String DELETE = "DELETE FROM coverage_requirements WHERE company_id = ? AND department_id = ?";
    private static final String INSERT = "INSERT INTO coverage_requirements (id, company_id, department_id, shift_id, "
            + "weekday, saturday, sunday, holiday, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";

    private final JdbcClient jdbcClient;

    CoverageJdbcAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public DepartmentCoverage find(UUID companyId, UUID departmentId) {
        var requirements = jdbcClient.sql(SELECT).params(companyId, departmentId)
                .query((row, index) -> new CoverageRequirement(row.getObject("shift_id", UUID.class),
                        row.getInt("weekday"), row.getInt("saturday"), row.getInt("sunday"), row.getInt("holiday")))
                .list();
        return new DepartmentCoverage(departmentId, requirements);
    }

    @Override
    public void replace(UUID companyId, DepartmentCoverage coverage) {
        jdbcClient.sql(DELETE).params(companyId, coverage.departmentId()).update();
        for (var item : coverage.requirements()) {
            jdbcClient.sql(INSERT).params(UUID.randomUUID(), companyId, coverage.departmentId(), item.shiftId(),
                    item.weekday(), item.saturday(), item.sunday(), item.holiday()).update();
        }
    }
}
