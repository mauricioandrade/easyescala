package br.com.easyescala.platform.service;

import br.com.easyescala.billing.SubscriptionView;
import br.com.easyescala.company.CompanySummary;
import br.com.easyescala.identity.AdminInvitation;
import java.util.Optional;

public record PlatformCompany(CompanySummary company, Optional<SubscriptionView> subscription, long activeEmployees,
        Optional<AdminInvitation> firstAdminInvitation) {
}
