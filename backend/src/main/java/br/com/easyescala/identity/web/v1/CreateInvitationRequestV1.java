package br.com.easyescala.identity.web.v1;

import br.com.easyescala.shared.tenant.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record CreateInvitationRequestV1(@NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 254) String email, @NotNull Role role, Set<@NotNull UUID> departmentIds) {
}
