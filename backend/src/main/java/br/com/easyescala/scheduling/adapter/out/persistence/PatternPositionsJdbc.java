package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.PatternPosition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class PatternPositionsJdbc {

    private static final String SELECT = "SELECT pattern_id, shift_id FROM schedule_pattern_positions "
            + "WHERE pattern_id IN (:ids) ORDER BY pattern_id, position";
    private static final String DELETE = "DELETE FROM schedule_pattern_positions WHERE pattern_id = ?";
    private static final String INSERT = "INSERT INTO schedule_pattern_positions "
            + "(pattern_id, company_id, position, shift_id) VALUES (?, ?, ?, ?)";

    private final JdbcClient jdbcClient;

    PatternPositionsJdbc(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    Map<UUID, List<PatternPosition>> findByPatterns(Collection<UUID> patternIds) {
        if (patternIds.isEmpty()) {
            return Map.of();
        }
        return jdbcClient.sql(SELECT).paramSource(new MapSqlParameterSource("ids", patternIds))
                .query((row, index) -> Map.entry(row.getObject("pattern_id", UUID.class),
                        new PatternPosition(row.getObject("shift_id", UUID.class))))
                .list().stream()
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toCollection(ArrayList::new))));
    }

    void replace(SchedulePatternEntity pattern, List<PatternPosition> positions) {
        jdbcClient.sql(DELETE).param(pattern.getId()).update();
        for (var index = 0; index < positions.size(); index++) {
            var shiftId = positions.get(index).shiftId();
            jdbcClient.sql(INSERT).params(pattern.getId(), pattern.getCompanyId(), index, shiftId).update();
        }
    }
}
