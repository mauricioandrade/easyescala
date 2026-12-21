package br.com.easyescala.identity.web.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AcceptInvitationRequestV1(@Size(max = 64) String password, boolean acceptTerms,
        @NotBlank @Size(max = 20) String termsVersion, @NotBlank @Size(max = 20) String privacyVersion) {
}
