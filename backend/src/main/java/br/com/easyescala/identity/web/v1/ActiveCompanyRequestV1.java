package br.com.easyescala.identity.web.v1;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ActiveCompanyRequestV1(@NotNull UUID companyId) {
}
