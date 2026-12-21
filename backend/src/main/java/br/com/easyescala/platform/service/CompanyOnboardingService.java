package br.com.easyescala.platform.service;

import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.company.CompanyService;
import br.com.easyescala.identity.InvitationService;
import br.com.easyescala.identity.NewInvitation;
import br.com.easyescala.shared.tenant.Role;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyOnboardingService {

    private final CompanyService companyService;
    private final SubscriptionService subscriptionService;
    private final InvitationService invitationService;

    CompanyOnboardingService(CompanyService companyService, SubscriptionService subscriptionService,
            InvitationService invitationService) {
        this.companyService = companyService;
        this.subscriptionService = subscriptionService;
        this.invitationService = invitationService;
    }

    @Transactional
    public UUID onboard(CompanyOnboarding onboarding, UUID platformAdminId) {
        var company = companyService.create(onboarding.company());
        subscriptionService.startTrial(company.id(), onboarding.trial(), platformAdminId);
        var admin = onboarding.admin();
        invitationService.invite(new NewInvitation(company.id(), admin.name(), admin.email(), Role.COMPANY_ADMIN),
                platformAdminId);
        return company.id();
    }
}
