package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.PatternUsagePort;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class PatternUsageAdapter implements PatternUsagePort {

    private static final String EXISTS = "SELECT EXISTS (SELECT 1 FROM pattern_assignments "
            + "WHERE company_id = ? AND pattern_id = ?)";

    private final JdbcClient jdbcClient;

    PatternUsageAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public boolean isInUse(UUID companyId, UUID patternId) {
        return jdbcClient.sql(EXISTS).params(companyId, patternId).query(Boolean.class).single();
    }
}
