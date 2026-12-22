package br.com.easyescala.identity.web.v1;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import java.util.UUID;

public record UpdateMemberDepartmentsRequestV1(
        @NotEmpty(message = "Escolha pelo menos um setor.") Set<@NotNull UUID> departmentIds) {
}
