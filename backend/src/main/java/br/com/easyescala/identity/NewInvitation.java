package br.com.easyescala.identity;

import br.com.easyescala.shared.tenant.Role;
import java.util.UUID;

public record NewInvitation(UUID companyId, String name, String email, Role role) {
}
