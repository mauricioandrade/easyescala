package br.com.easyescala.shared.audit;

import br.com.easyescala.shared.tenant.TenantContext;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AuditLog {

    private static final String INSERT = """
            INSERT INTO audit_events (id, company_id, actor_user_id, type, target_id, payload, occurred_at)
            VALUES (?, ?, ?, ?, ?, CAST(? AS jsonb), ?)
            """;

    private final JdbcClient jdbcClient;
    private final JsonMapper jsonMapper;
    private final Clock clock;

    AuditLog(JdbcClient jdbcClient, JsonMapper jsonMapper, Clock clock) {
        this.jdbcClient = jdbcClient;
        this.jsonMapper = jsonMapper;
        this.clock = clock;
    }

    public void record(AuditEntry entry) {
        var companyId = entry.companyId() != null ? entry.companyId() : TenantContext.companyId().orElse(null);
        jdbcClient.sql(INSERT)
                .params(UUID.randomUUID(), companyId, TenantContext.userId().orElse(null), entry.type(),
                        entry.targetId(), jsonMapper.writeValueAsString(entry.payload()),
                        Timestamp.from(clock.instant()))
                .update();
    }
}
