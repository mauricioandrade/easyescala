package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.HolidayBalanceRepositoryPort;
import br.com.easyescala.scheduling.domain.holiday.HolidayOpening;
import br.com.easyescala.shared.tenant.AccessScope;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class HolidayBalanceJdbcAdapter implements HolidayBalanceRepositoryPort {

    private static final String SELECT = "SELECT DISTINCT ON (employee_id) employee_id, as_of, owed_days, "
            + "holidays_worked_in_year, note FROM holiday_balance_openings "
            + "WHERE company_id = :companyId AND employee_id IN (:employeeIds) "
            + "ORDER BY employee_id, created_at DESC, id";
    private static final String INSERT = "INSERT INTO holiday_balance_openings (id, company_id, employee_id, as_of, "
            + "owed_days, holidays_worked_in_year, note, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final JdbcClient jdbcClient;
    private final Clock clock;

    HolidayBalanceJdbcAdapter(JdbcClient jdbcClient, Clock clock) {
        this.jdbcClient = jdbcClient;
        this.clock = clock;
    }

    @Override
    public Map<UUID, OpeningRecord> findOpenings(UUID companyId, Collection<UUID> employeeIds) {
        if (employeeIds.isEmpty()) {
            return Map.of();
        }
        return jdbcClient.sql(SELECT).param("companyId", companyId).param("employeeIds", employeeIds)
                .query((row, index) -> Map.entry(row.getObject("employee_id", UUID.class), toRecord(row))).list()
                .stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public void add(AccessScope scope, UUID employeeId, OpeningRecord added) {
        var opening = added.opening();
        jdbcClient.sql(INSERT).params(UUID.randomUUID(), scope.requireCompanyId(), employeeId, opening.asOf(),
                opening.owedDays(), opening.holidaysWorkedInYear(), added.note(), scope.userId(),
                clock.instant().atOffset(ZoneOffset.UTC)).update();
    }

    private static OpeningRecord toRecord(ResultSet row) throws SQLException {
        var opening = new HolidayOpening(row.getObject("as_of", LocalDate.class), row.getInt("owed_days"),
                row.getInt("holidays_worked_in_year"));
        return new OpeningRecord(opening, row.getString("note"));
    }
}
