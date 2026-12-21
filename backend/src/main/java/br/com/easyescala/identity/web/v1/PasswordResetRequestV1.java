package br.com.easyescala.identity.web.v1;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetRequestV1(@NotBlank @Email @Size(max = 254) String email) {
}
