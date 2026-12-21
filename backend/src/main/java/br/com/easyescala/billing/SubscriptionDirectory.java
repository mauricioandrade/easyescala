package br.com.easyescala.billing;

import br.com.easyescala.billing.data.SubscriptionRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SubscriptionDirectory {

    private final SubscriptionRepository subscriptions;
    private final SubscriptionViews views;

    SubscriptionDirectory(SubscriptionRepository subscriptions, SubscriptionViews views) {
        this.subscriptions = subscriptions;
        this.views = views;
    }

    public Map<UUID, SubscriptionView> findForCompanies(Collection<UUID> companyIds) {
        if (companyIds.isEmpty()) {
            return Map.of();
        }
        return subscriptions.findByCompanyIdIn(companyIds).stream()
                .map(views::toView)
                .collect(Collectors.toMap(SubscriptionView::companyId, Function.identity()));
    }

    public List<UUID> companyIdsWithStatus(SubscriptionStatus status) {
        return subscriptions.findCompanyIdsByStatus(status);
    }
}
