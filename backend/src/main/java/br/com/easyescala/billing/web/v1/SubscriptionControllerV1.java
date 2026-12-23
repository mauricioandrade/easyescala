package br.com.easyescala.billing.web.v1;

import br.com.easyescala.billing.ActiveEmployeeCounter;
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
    private final ActiveEmployeeCounter employeeCounter;

    SubscriptionControllerV1(SubscriptionService subscriptionService, ActiveEmployeeCounter employeeCounter) {
        this.subscriptionService = subscriptionService;
        this.employeeCounter = employeeCounter;
    }

    @GetMapping
    SubscriptionV1 current() {
        var companyId = TenantContext.scope().orElseThrow().requireCompanyId();
        return subscriptionService.findForCompany(companyId)
                .map(view -> SubscriptionV1.from(view, employeeCounter.countActive(companyId)))
                .orElseThrow(NotFoundException::new);
    }
}
