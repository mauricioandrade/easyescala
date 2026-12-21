package br.com.easyescala.billing.data;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class SubscriptionHistoryStore {

    private static final TypeReference<Map<String, Map<String, Object>>> CHANGES_TYPE = new TypeReference<>() {
    };

    private final JdbcClient jdbcClient;
    private final JsonMapper jsonMapper;

    SubscriptionHistoryStore(JdbcClient jdbcClient, JsonMapper jsonMapper) {
        this.jdbcClient = jdbcClient;
        this.jsonMapper = jsonMapper;
    }

    public void append(UUID companyId, Entry entry) {
        jdbcClient.sql("""
                INSERT INTO subscription_history (id, company_id, changed_by, changed_at, changes, note)
                VALUES (?, ?, ?, ?, CAST(? AS jsonb), ?)
                """)
                .params(UUID.randomUUID(), companyId, entry.changedBy(), Timestamp.from(entry.changedAt()),
                        jsonMapper.writeValueAsString(entry.changes()), entry.note())
                .update();
    }

    public Page<Entry> page(UUID companyId, Pageable pageable) {
        var total = jdbcClient.sql("SELECT count(*) FROM subscription_history WHERE company_id = ?")
                .param(companyId).query(Long.class).single();
        List<Entry> content = jdbcClient.sql("""
                SELECT changed_by, changed_at, changes::text AS changes, note FROM subscription_history
                WHERE company_id = ? ORDER BY changed_at DESC LIMIT ? OFFSET ?
                """)
                .params(companyId, pageable.getPageSize(), pageable.getOffset())
                .query((row, index) -> new Entry(row.getObject("changed_by", UUID.class),
                        row.getTimestamp("changed_at").toInstant(),
                        jsonMapper.readValue(row.getString("changes"), CHANGES_TYPE), row.getString("note")))
                .list();
        return new PageImpl<>(content, pageable, total);
    }

    public record Entry(UUID changedBy, Instant changedAt, Map<String, Map<String, Object>> changes, String note) {
    }
}
