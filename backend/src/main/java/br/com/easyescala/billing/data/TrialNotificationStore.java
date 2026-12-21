package br.com.easyescala.billing.data;

import br.com.easyescala.billing.TrialMilestone;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TrialNotificationStore {

    private final JdbcClient jdbcClient;

    TrialNotificationStore(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public boolean markSent(UUID companyId, TrialMilestone milestone, Instant now) {
        return jdbcClient.sql("""
                INSERT INTO trial_notifications (company_id, milestone, sent_at) VALUES (?, ?, ?)
                ON CONFLICT (company_id, milestone) DO NOTHING
                """).params(companyId, milestone.name(), Timestamp.from(now)).update() == 1;
    }
}
