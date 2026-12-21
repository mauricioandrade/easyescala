package br.com.easyescala.platform.service;

import br.com.easyescala.billing.ActiveEmployeeCounter;
import br.com.easyescala.billing.SubscriptionDirectory;
import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.company.CompanySearch;
import br.com.easyescala.company.CompanySummary;
import br.com.easyescala.identity.FirstAdminInvitations;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PlatformCompanyQueryService {

    private final CompanyDirectory companies;
    private final SubscriptionDirectory subscriptions;
    private final FirstAdminInvitations invitations;
    private final ActiveEmployeeCounter employeeCounter;

    PlatformCompanyQueryService(CompanyDirectory companies, SubscriptionDirectory subscriptions,
            FirstAdminInvitations invitations, ActiveEmployeeCounter employeeCounter) {
        this.companies = companies;
        this.subscriptions = subscriptions;
        this.invitations = invitations;
        this.employeeCounter = employeeCounter;
    }

    public Page<PlatformCompany> list(PlatformCompanyFilter filter, Pageable pageable) {
        var search = filter.status() == null
                ? CompanySearch.anywhere(filter.text())
                : CompanySearch.within(subscriptions.companyIdsWithStatus(filter.status()), filter.text());
        var page = companies.search(search, pageable);
        var ids = page.map(CompanySummary::id).getContent();
        var subscriptionByCompany = subscriptions.findForCompanies(ids);
        var invitationByCompany = invitations.findForCompanies(ids);
        return page.map(company -> new PlatformCompany(company,
                Optional.ofNullable(subscriptionByCompany.get(company.id())), employeeCounter.countActive(company.id()),
                Optional.ofNullable(invitationByCompany.get(company.id()))));
    }

    public Optional<PlatformCompany> find(UUID companyId) {
        return companies.findSummary(companyId).map(company -> new PlatformCompany(company,
                Optional.ofNullable(subscriptions.findForCompanies(List.of(companyId)).get(companyId)),
                employeeCounter.countActive(companyId), invitations.find(companyId)));
    }
}
