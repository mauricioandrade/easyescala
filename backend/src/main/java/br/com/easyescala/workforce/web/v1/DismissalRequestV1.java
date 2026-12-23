package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.Dismissal;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DismissalRequestV1(@NotNull LocalDate dismissalDate) {

    Dismissal toDismissal(long expectedVersion) {
        return new Dismissal(dismissalDate, expectedVersion);
    }
}
