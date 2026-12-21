package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.SubscriptionView;
import br.com.easyescala.identity.AdminInvitation;
import br.com.easyescala.platform.service.PlatformCompany;
import java.time.LocalDate;
import java.util.UUID;

public record CompanySummaryV1(UUID id, String cnpj, String legalName, String tradeName, SubscriptionStatus status,
        String plan, Integer maxActiveEmployees, LocalDate trialEndsOn, long activeEmployees,
        String firstAdminInvitationStatus) {

    static CompanySummaryV1 from(PlatformCompany platformCompany) {
        var company = platformCompany.company();
        var subscription = platformCompany.subscription();
        return new CompanySummaryV1(company.id(), company.cnpj(), company.legalName(), company.tradeName(),
                subscription.map(SubscriptionView::status).orElse(null),
                subscription.map(SubscriptionView::plan).orElse(null),
                subscription.map(SubscriptionView::maxActiveEmployees).orElse(null),
                subscription.map(SubscriptionView::trialEndsOn).orElse(null), platformCompany.activeEmployees(),
                platformCompany.firstAdminInvitation().map(AdminInvitation::status).orElse(null));
    }
}
