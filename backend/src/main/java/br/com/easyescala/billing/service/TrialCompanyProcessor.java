package br.com.easyescala.billing.service;

import br.com.easyescala.billing.SubscriptionChange;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.billing.SubscriptionService.ChangeContext;
import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.TrialMilestoneReached;
import br.com.easyescala.billing.data.TrialNotificationStore;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class TrialCompanyProcessor {

    static final String SUSPENSION_NOTE =
            "Teste grátis encerrado sem mudança de status: empresa suspensa automaticamente.";

    private final SubscriptionService subscriptionService;
    private final TrialNotificationStore trialNotifications;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    TrialCompanyProcessor(SubscriptionService subscriptionService, TrialNotificationStore trialNotifications,
            ApplicationEventPublisher events, Clock clock) {
        this.subscriptionService = subscriptionService;
        this.trialNotifications = trialNotifications;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    void process(UUID companyId) {
        var subscription = subscriptionService.findForCompany(companyId)
                .filter(found -> found.status() == SubscriptionStatus.TRIAL && found.trialEndsOn() != null)
                .orElse(null);
        if (subscription == null) {
            return;
        }
        var today = LocalDate.now(clock);
        var endsOn = subscription.trialEndsOn();
        if (TrialSchedule.shouldSuspend(today, endsOn)) {
            var suspension = new SubscriptionChange(null, null, null, SubscriptionStatus.SUSPENDED);
            subscriptionService.change(companyId, suspension,
                    new ChangeContext(null, SUSPENSION_NOTE, null));
            return;
        }
        TrialSchedule.dueMilestone(today, endsOn)
                .filter(milestone -> trialNotifications.markSent(companyId, milestone, clock.instant()))
                .ifPresent(milestone -> events.publishEvent(new TrialMilestoneReached(companyId, milestone, endsOn)));
    }
}
