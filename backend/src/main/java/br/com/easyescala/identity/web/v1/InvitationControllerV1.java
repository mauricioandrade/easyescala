package br.com.easyescala.identity.web.v1;

import br.com.easyescala.identity.InvitationFilter;
import br.com.easyescala.identity.InvitationService;
import br.com.easyescala.identity.NewInvitation;
import br.com.easyescala.identity.data.InvitationStatus;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invitations")
class InvitationControllerV1 {

    private final InvitationService invitationService;

    InvitationControllerV1(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @GetMapping
    PageResponse<InvitationV1> list(@RequestParam(required = false) InvitationStatus status,
            @RequestParam(required = false) Role role,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invitationService.list(scope().requireCompanyId(), new InvitationFilter(status, role), pageable);
        return PageResponse.from(page, InvitationV1::from);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    InvitationV1 create(@Valid @RequestBody CreateInvitationRequestV1 body) {
        var scope = scope();
        var request = new NewInvitation(scope.requireCompanyId(), body.name(), body.email(), body.role(),
                body.departmentIds());
        return InvitationV1.from(invitationService.invite(request, scope.userId()));
    }

    @PostMapping("/{id}/resend")
    InvitationV1 resend(@PathVariable UUID id) {
        return InvitationV1.from(invitationService.resend(scope().requireCompanyId(), id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@PathVariable UUID id) {
        invitationService.revoke(scope().requireCompanyId(), id);
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
