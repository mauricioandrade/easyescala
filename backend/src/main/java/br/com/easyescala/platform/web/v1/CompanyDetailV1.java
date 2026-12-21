package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.SubscriptionView;
import br.com.easyescala.platform.service.PlatformCompany;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CompanyDetailV1(UUID id, String cnpj, String legalName, String tradeName, String state, String city,
        Instant createdAt, SubscriptionStatus status, String plan, Integer maxActiveEmployees, LocalDate trialEndsOn,
        Integer trialDaysLeft, long activeEmployees, AdminInvitationV1 firstAdminInvitation) {

    static CompanyDetailV1 from(PlatformCompany platformCompany) {
        var company = platformCompany.company();
        var subscription = platformCompany.subscription();
        return new CompanyDetailV1(company.id(), company.cnpj(), company.legalName(), company.tradeName(),
                company.state(), company.city(), company.createdAt(),
                subscription.map(SubscriptionView::status).orElse(null),
                subscription.map(SubscriptionView::plan).orElse(null),
                subscription.map(SubscriptionView::maxActiveEmployees).orElse(null),
                subscription.map(SubscriptionView::trialEndsOn).orElse(null),
                subscription.map(SubscriptionView::trialDaysLeft).orElse(null), platformCompany.activeEmployees(),
                platformCompany.firstAdminInvitation().map(AdminInvitationV1::from).orElse(null));
    }
}
