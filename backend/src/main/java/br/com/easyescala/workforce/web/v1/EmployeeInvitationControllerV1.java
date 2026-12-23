package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.workforce.service.EmployeeInvitationService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees/{id}/invitation")
class EmployeeInvitationControllerV1 {

    private final EmployeeInvitationService invitations;

    EmployeeInvitationControllerV1(EmployeeInvitationService invitations) {
        this.invitations = invitations;
    }

    @PostMapping
    ResponseEntity<EmployeeDetailV1> invite(@PathVariable UUID id) {
        return EmployeeControllerV1.ok(invitations.invite(scope(), id));
    }

    @DeleteMapping
    ResponseEntity<Void> revoke(@PathVariable UUID id) {
        invitations.revoke(scope(), id);
        return ResponseEntity.noContent().build();
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
