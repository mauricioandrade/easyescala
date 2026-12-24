package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.KnownWarningsUseCase.DepartmentWarning;
import br.com.easyescala.scheduling.domain.RuleCode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

record KnownWarningV1(UUID id, RuleCode ruleCode, List<WarnedEmployeeV1> employees, String reason, UUID createdBy,
        Instant createdAt) {

    static KnownWarningV1 from(DepartmentWarning found) {
        var record = found.warning();
        var employees = found.employees().stream()
                .map(member -> new WarnedEmployeeV1(member.employeeId(), member.name())).toList();
        return new KnownWarningV1(record.warning().id(), record.warning().code(), employees, record.reason(),
                record.createdBy(), record.createdAt());
    }

    record WarnedEmployeeV1(UUID id, String name) {
    }

    record CreatedWarningV1(UUID id) {
    }
}
