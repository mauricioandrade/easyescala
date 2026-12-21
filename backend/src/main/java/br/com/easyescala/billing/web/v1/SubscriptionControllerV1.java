package br.com.easyescala.billing.web.v1;

import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.TenantContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscription")
class SubscriptionControllerV1 {

    private final SubscriptionService subscriptionService;

    SubscriptionControllerV1(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    SubscriptionV1 current() {
        var companyId = TenantContext.scope().orElseThrow().requireCompanyId();
        return subscriptionService.findForCompany(companyId)
                .map(SubscriptionV1::from)
                .orElseThrow(NotFoundException::new);
    }
}
