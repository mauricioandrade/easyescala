package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.KnownWarningsUseCase.NewKnownWarning;
import br.com.easyescala.scheduling.domain.RuleCode;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

record KnownWarningRequestV1(
        @NotNull RuleCode ruleCode,
        @NotEmpty @Size(max = 200) Set<@NotNull UUID> employeeIds,
        @NotNull @Size(min = 10, max = 500, message = "Escreva o motivo com 10 a 500 letras.") String reason) {

    KnownWarningRequestV1 {
        reason = reason == null ? null : reason.strip();
    }

    NewKnownWarning toNewWarning() {
        return new NewKnownWarning(ruleCode, employeeIds, reason);
    }
}
