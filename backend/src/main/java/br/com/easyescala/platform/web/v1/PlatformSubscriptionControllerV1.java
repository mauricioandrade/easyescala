package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionService.ChangeContext;
import br.com.easyescala.identity.FirstAdminInvitations;
import br.com.easyescala.platform.service.PlatformSubscriptionService;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(PlatformCompanyControllerV1.BASE_PATH + "/{id}")
class PlatformSubscriptionControllerV1 {

    private final PlatformSubscriptionService subscriptionService;
    private final FirstAdminInvitations firstAdminInvitations;
    private final PlatformCompanyResponses responses;

    PlatformSubscriptionControllerV1(PlatformSubscriptionService subscriptionService,
            FirstAdminInvitations firstAdminInvitations, PlatformCompanyResponses responses) {
        this.subscriptionService = subscriptionService;
        this.firstAdminInvitations = firstAdminInvitations;
        this.responses = responses;
    }

    @PatchMapping("/subscription")
    ResponseEntity<CompanyDetailV1> update(@PathVariable UUID id,
            @RequestHeader(name = HttpHeaders.IF_MATCH, required = false) String ifMatch,
            @Valid @RequestBody UpdateSubscriptionRequestV1 body) {
        var expectedVersion = SubscriptionEntityTag.parseRequired(ifMatch);
        var context = new ChangeContext(TenantContext.userId().orElseThrow(), body.note().strip(), expectedVersion);
        subscriptionService.change(id, body.toChange(), context);
        return responses.detail(id);
    }

    @GetMapping("/subscription-history")
    PageResponse<SubscriptionChangeV1> history(@PathVariable UUID id, Pageable pageable) {
        return PageResponse.from(subscriptionService.history(id, pageable), SubscriptionChangeV1::from);
    }

    @PostMapping("/admin-invitation/resend")
    AdminInvitationV1 resendAdminInvitation(@PathVariable UUID id) {
        return AdminInvitationV1.from(firstAdminInvitations.resend(id));
    }
}
