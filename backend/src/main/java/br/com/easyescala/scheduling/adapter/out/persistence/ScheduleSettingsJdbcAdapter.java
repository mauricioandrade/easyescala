package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.SettingsRepositoryPort;
import br.com.easyescala.scheduling.domain.ScheduleSettings;
import java.time.DayOfWeek;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class ScheduleSettingsJdbcAdapter implements SettingsRepositoryPort {

    private static final String SELECT = "SELECT week_start, commerce, version FROM schedule_settings "
            + "WHERE company_id = ?";
    private static final String INSERT = "INSERT INTO schedule_settings (company_id, week_start, commerce, version) "
            + "VALUES (?, ?, ?, 1) ON CONFLICT (company_id) DO NOTHING";
    private static final String UPDATE = "UPDATE schedule_settings SET week_start = ?, commerce = ?, "
            + "version = version + 1 WHERE company_id = ? AND version = ?";

    private final JdbcClient jdbcClient;

    ScheduleSettingsJdbcAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<ScheduleSettings> find(UUID companyId) {
        return jdbcClient.sql(SELECT).param(companyId)
                .query((row, index) -> new ScheduleSettings(DayOfWeek.of(row.getInt("week_start")),
                        row.getBoolean("commerce"), row.getLong("version")))
                .optional();
    }

    @Override
    public ScheduleSettings save(UUID companyId, ScheduleSettings settings) {
        var weekStart = settings.weekStart().getValue();
        var changed = settings.version() == 0
                ? jdbcClient.sql(INSERT).params(companyId, weekStart, settings.commerce()).update()
                : jdbcClient.sql(UPDATE).params(weekStart, settings.commerce(), companyId, settings.version()).update();
        if (changed == 0) {
            throw new OptimisticLockingFailureException("Schedule settings changed concurrently");
        }
        return new ScheduleSettings(settings.weekStart(), settings.commerce(), settings.version() + 1);
    }
}
