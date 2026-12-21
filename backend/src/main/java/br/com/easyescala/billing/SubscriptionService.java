package br.com.easyescala.billing;

import br.com.easyescala.billing.data.Subscription;
import br.com.easyescala.billing.data.SubscriptionHistoryStore;
import br.com.easyescala.billing.data.SubscriptionHistoryStore.Entry;
import br.com.easyescala.billing.data.SubscriptionRepository;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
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
    private final Clock clock;

    SubscriptionService(SubscriptionRepository subscriptions, SubscriptionHistoryStore history, Clock clock) {
        this.subscriptions = subscriptions;
        this.history = history;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionView startTrial(UUID companyId, TrialRequest request, UUID actorId) {
        var trialEndsOn = today().plusDays(request.trialDays());
        var subscription = subscriptions.saveAndFlush(
                new Subscription(companyId, request.plan(), request.maxActiveEmployees(), trialEndsOn, clock.instant()));
        var changes = new LinkedHashMap<String, Map<String, Object>>();
        changes.put("status", diff(null, SubscriptionStatus.TRIAL.name()));
        changes.put("plan", diff(null, request.plan()));
        changes.put("maxActiveEmployees", diff(null, request.maxActiveEmployees()));
        changes.put("trialEndsOn", diff(null, trialEndsOn.toString()));
        history.append(companyId, new Entry(actorId, clock.instant(), changes, TRIAL_STARTED_NOTE));
        return toView(subscription);
    }

    @Transactional
    public SubscriptionView change(UUID companyId, SubscriptionChange change, ChangeContext context) {
        var subscription = subscriptions.findByCompanyId(companyId).orElseThrow(NotFoundException::new);
        if (context.expectedVersion() != null && context.expectedVersion() != subscription.getVersion()) {
            throw new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version",
                    "A assinatura foi alterada por outra pessoa. Recarregue e tente de novo.");
        }
        var changes = apply(subscription, change);
        if (!changes.isEmpty()) {
            subscription.touch(clock.instant());
            subscriptions.saveAndFlush(subscription);
            history.append(companyId, new Entry(context.actorId(), clock.instant(), changes, context.note()));
        }
        return toView(subscription);
    }

    private static Map<String, Map<String, Object>> apply(Subscription subscription, SubscriptionChange change) {
        var changes = new LinkedHashMap<String, Map<String, Object>>();
        if (change.plan() != null && !change.plan().equals(subscription.getPlan())) {
            changes.put("plan", diff(subscription.getPlan(), change.plan()));
            subscription.changePlan(change.plan());
        }
        if (change.maxActiveEmployees() != null && change.maxActiveEmployees() != subscription.getMaxActiveEmployees()) {
            changes.put("maxActiveEmployees", diff(subscription.getMaxActiveEmployees(), change.maxActiveEmployees()));
            subscription.changeMaxActiveEmployees(change.maxActiveEmployees());
        }
        if (change.trialEndsOn() != null && !change.trialEndsOn().equals(subscription.getTrialEndsOn())) {
            changes.put("trialEndsOn", diff(Objects.toString(subscription.getTrialEndsOn(), null), change.trialEndsOn().toString()));
            subscription.changeTrialEndsOn(change.trialEndsOn());
        }
        if (change.status() != null && change.status() != subscription.getStatus()) {
            changes.put("status", diff(subscription.getStatus().name(), change.status().name()));
            subscription.changeStatus(change.status());
        }
        return changes;
    }

    private static Map<String, Object> diff(Object from, Object to) {
        var value = new HashMap<String, Object>();
        value.put("from", from);
        value.put("to", to);
        return value;
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionView> findForCompany(UUID companyId) {
        return subscriptions.findByCompanyId(companyId).map(this::toView);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionHistoryView> history(UUID companyId, Pageable pageable) {
        return history.page(companyId, pageable)
                .map(entry -> new SubscriptionHistoryView(entry.changedAt(), entry.changedBy(), entry.changes(), entry.note()));
    }

    @Transactional(readOnly = true)
    public boolean isReadOnly(UUID companyId) {
        return subscriptions.findByCompanyId(companyId).map(s -> s.getStatus().isReadOnly()).orElse(false);
    }

    private SubscriptionView toView(Subscription subscription) {
        Integer daysLeft = null;
        if (subscription.getStatus() == SubscriptionStatus.TRIAL && subscription.getTrialEndsOn() != null) {
            daysLeft = (int) Math.max(0, ChronoUnit.DAYS.between(today(), subscription.getTrialEndsOn()));
        }
        return new SubscriptionView(subscription.getCompanyId(), subscription.getPlan(),
                subscription.getMaxActiveEmployees(), subscription.getStatus(), subscription.getTrialEndsOn(), daysLeft,
                subscription.getVersion());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    public record TrialRequest(String plan, int maxActiveEmployees, int trialDays) {
    }

    public record ChangeContext(UUID actorId, String note, Long expectedVersion) {
    }
}
