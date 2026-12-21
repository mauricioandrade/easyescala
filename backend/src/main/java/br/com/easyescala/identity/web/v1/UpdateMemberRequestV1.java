package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.data.MembershipStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRequestV1(@NotNull MembershipStatus status) {
}
