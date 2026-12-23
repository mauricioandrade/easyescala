package br.com.easyescala.company.web.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

record DepartmentRequestV1(@NotNull UUID establishmentId, @NotBlank @Size(max = 120) String name) {
}
