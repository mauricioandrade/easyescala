package br.com.easyescala.platform.service;

import br.com.easyescala.billing.SubscriptionChange;
import br.com.easyescala.billing.SubscriptionHistoryView;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.billing.SubscriptionService.ChangeContext;
import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.UserDirectory;
import br.com.easyescala.shared.error.NotFoundException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformSubscriptionService {

    private final CompanyDirectory companies;
    private final SubscriptionService subscriptionService;
    private final UserDirectory users;

    PlatformSubscriptionService(CompanyDirectory companies, SubscriptionService subscriptionService,
            UserDirectory users) {
        this.companies = companies;
        this.subscriptionService = subscriptionService;
        this.users = users;
    }

    @Transactional
    public void change(UUID companyId, SubscriptionChange change, ChangeContext context) {
        requireCompany(companyId);
        subscriptionService.change(companyId, change, context);
    }

    @Transactional(readOnly = true)
    public Page<HistoryEntry> history(UUID companyId, Pageable pageable) {
        requireCompany(companyId);
        var page = subscriptionService.history(companyId, pageable);
        var authorIds = page.getContent().stream().map(SubscriptionHistoryView::changedBy).filter(Objects::nonNull)
                .distinct().toList();
        var names = users.findNames(authorIds);
        return page.map(entry -> new HistoryEntry(entry,
                entry.changedBy() == null ? null : names.get(entry.changedBy())));
    }

    private void requireCompany(UUID companyId) {
        if (companies.findSummary(companyId).isEmpty()) {
            throw new NotFoundException();
        }
    }

    public record HistoryEntry(SubscriptionHistoryView change, String changedByName) {
    }
}
