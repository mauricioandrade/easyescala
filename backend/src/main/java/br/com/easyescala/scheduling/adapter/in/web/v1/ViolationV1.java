package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

record ViolationV1(String key, RuleCode code, Severity severity, UUID employeeId, List<LocalDate> dates,
        Map<String, Object> facts, String legalSource, boolean known) {

    static ViolationV1 from(Violation violation) {
        return new ViolationV1(violation.key().value(), violation.code(), violation.severity(),
                violation.employeeId(), violation.dates(), violation.facts(), violation.legalSource(),
                violation.known());
    }
}
