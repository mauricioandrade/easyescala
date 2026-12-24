package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes the snapshot of the violations a schedule was published with.
 */
@Component
class PublishedViolationsJson {

    private final JsonMapper jsonMapper;

    PublishedViolationsJson(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    String write(List<Violation> violations) {
        return jsonMapper.writeValueAsString(violations.stream().map(Snapshot::of).toList());
    }

    private record Snapshot(String key, RuleCode code, Severity severity, UUID employeeId, List<LocalDate> dates,
            Map<String, Object> facts, String legalSource, boolean known) {

        private static Snapshot of(Violation violation) {
            return new Snapshot(violation.key().value(), violation.code(), violation.severity(),
                    violation.employeeId(), violation.dates(), violation.facts(), violation.legalSource(),
                    violation.known());
        }
    }
}
