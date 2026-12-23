package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.PositionOverride;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class AssignmentOverridesJdbc {

    private static final String SELECT = "SELECT assignment_id, position, shift_id FROM pattern_assignment_overrides "
            + "WHERE assignment_id IN (:ids) ORDER BY assignment_id, position";
    private static final String INSERT = "INSERT INTO pattern_assignment_overrides "
            + "(assignment_id, company_id, position, shift_id) VALUES (?, ?, ?, ?)";

    private final JdbcClient jdbcClient;

    AssignmentOverridesJdbc(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    Map<UUID, List<PositionOverride>> findByAssignments(Collection<UUID> assignmentIds) {
        if (assignmentIds.isEmpty()) {
            return Map.of();
        }
        return jdbcClient.sql(SELECT).param("ids", assignmentIds)
                .query((row, index) -> Map.entry(row.getObject("assignment_id", UUID.class),
                        new PositionOverride(row.getInt("position"),
                                new PatternPosition(row.getObject("shift_id", UUID.class)))))
                .list().stream()
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));
    }

    void insert(UUID companyId, PatternAssignment assignment) {
        for (var override : assignment.overrides()) {
            jdbcClient.sql(INSERT)
                    .params(assignment.id(), companyId, override.position(), override.value().shiftId()).update();
        }
    }
}
