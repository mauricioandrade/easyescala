package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.EmployeeWarning;

public record WarningV1(String code, String severity, String message, String legalSource) {

    static WarningV1 from(EmployeeWarning warning) {
        return new WarningV1(warning.code(), warning.severity(), warning.message(), warning.legalSource());
    }
}
