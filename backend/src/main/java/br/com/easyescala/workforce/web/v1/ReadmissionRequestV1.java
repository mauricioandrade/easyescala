package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.Readmission;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ReadmissionRequestV1(@NotNull LocalDate admissionDate, @NotNull UUID departmentId) {

    Readmission toReadmission(long expectedVersion) {
        return new Readmission(admissionDate, departmentId, expectedVersion);
    }
}
