package br.com.easyescala.billing;

import br.com.easyescala.billing.data.Subscription;
import br.com.easyescala.billing.data.SubscriptionHistoryStore;
import br.com.easyescala.billing.data.SubscriptionHistoryStore.Entry;
import br.com.easyescala.billing.data.SubscriptionRepository;
import br.com.easyescala.billing.service.SubscriptionChanges;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionService {

    static final String TRIAL_STARTED_NOTE = "Teste grátis iniciado no cadastro da empresa.";

    private final SubscriptionRepository subscriptions;
    private final SubscriptionHistoryStore history;
    private final SubscriptionViews views;
    private final Clock clock;

    SubscriptionService(SubscriptionRepository subscriptions, SubscriptionHistoryStore history, SubscriptionViews views,
            Clock clock) {
        this.subscriptions = subscriptions;
        this.history = history;
        this.views = views;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionView startTrial(UUID companyId, TrialRequest request, UUID actorId) {
        var trialEndsOn = today().plusDays(request.trialDays());
        var subscription = subscriptions.saveAndFlush(
                new Subscription(companyId, request.plan(), request.maxActiveEmployees(), trialEndsOn,
                        clock.instant()));
        var changes = new LinkedHashMap<String, Map<String, Object>>();
        changes.put("status", SubscriptionChanges.diff(null, SubscriptionStatus.TRIAL.name()));
        changes.put("plan", SubscriptionChanges.diff(null, request.plan()));
        changes.put("maxActiveEmployees", SubscriptionChanges.diff(null, request.maxActiveEmployees()));
        changes.put("trialEndsOn", SubscriptionChanges.diff(null, trialEndsOn.toString()));
        history.append(companyId, new Entry(actorId, clock.instant(), changes, TRIAL_STARTED_NOTE));
        return views.toView(subscription);
    }

    @Transactional
    public SubscriptionView change(UUID companyId, SubscriptionChange change, ChangeContext context) {
        var subscription = subscriptions.findByCompanyId(companyId).orElseThrow(NotFoundException::new);
        if (context.expectedVersion() != null && context.expectedVersion() != subscription.getVersion()) {
            throw new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version",
                    "A assinatura foi alterada por outra pessoa. Recarregue e tente de novo.");
        }
        var changes = SubscriptionChanges.apply(subscription, change);
        if (!changes.isEmpty()) {
            subscription.touch(clock.instant());
            subscriptions.saveAndFlush(subscription);
            history.append(companyId, new Entry(context.actorId(), clock.instant(), changes, context.note()));
        }
        return views.toView(subscription);
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionView> findForCompany(UUID companyId) {
        return subscriptions.findByCompanyId(companyId).map(views::toView);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionHistoryView> history(UUID companyId, Pageable pageable) {
        return history.page(companyId, pageable)
                .map(entry -> new SubscriptionHistoryView(entry.changedAt(), entry.changedBy(), entry.changes(),
                        entry.note()));
    }

    @Transactional(readOnly = true)
    public boolean isReadOnly(UUID companyId) {
        return subscriptions.findByCompanyId(companyId).map(s -> s.getStatus().isReadOnly()).orElse(false);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    public record TrialRequest(String plan, int maxActiveEmployees, int trialDays) {
    }

    public record ChangeContext(UUID actorId, String note, Long expectedVersion) {
    }
}
