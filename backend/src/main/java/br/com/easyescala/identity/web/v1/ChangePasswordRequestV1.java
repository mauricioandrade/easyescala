package br.com.easyescala.identity.web.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestV1(@NotBlank @Size(max = 64) String currentPassword,
        @NotBlank @Size(max = 64) String newPassword) {
}
