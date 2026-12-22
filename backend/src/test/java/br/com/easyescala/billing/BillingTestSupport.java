package br.com.easyescala.billing;

import br.com.easyescala.billing.SubscriptionService.ChangeContext;
import br.com.easyescala.billing.SubscriptionService.TrialRequest;
import br.com.easyescala.shared.tenant.TenantContext;
import java.util.UUID;

public final class BillingTestSupport {

    private BillingTestSupport() {
    }

    public static void startTrial(SubscriptionService service, UUID companyId, int days) {
        TenantContext.runAsSystem(() -> service.startTrial(companyId, new TrialRequest("Básico", 25, days), null));
    }

    public static void changeLimit(SubscriptionService service, UUID companyId, int maxActiveEmployees) {
        TenantContext.runAsSystem(() -> service.change(companyId,
                new SubscriptionChange(null, maxActiveEmployees, null, null),
                new ChangeContext(null, "Mudança de limite no teste", null)));
    }

    public static void changeStatus(SubscriptionService service, UUID companyId, SubscriptionStatus status) {
        TenantContext.runAsSystem(() -> service.change(companyId, new SubscriptionChange(null, null, null, status),
                new ChangeContext(null, "Mudança de status no teste", null)));
    }
}
