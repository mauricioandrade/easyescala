package br.com.easyescala.identity;

import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.shared.tenant.Role;

public record InvitationFilter(InvitationStatus status, Role role) {
}
