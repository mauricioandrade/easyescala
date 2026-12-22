package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.Transfer;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record TransferRequestV1(@NotNull UUID departmentId, @NotNull LocalDate startDate) {

    Transfer toTransfer(long expectedVersion) {
        return new Transfer(departmentId, startDate, expectedVersion);
    }
}
