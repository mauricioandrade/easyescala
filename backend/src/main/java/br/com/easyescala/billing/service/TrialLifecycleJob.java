package br.com.easyescala.billing.service;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.data.SubscriptionRepository;
import br.com.easyescala.shared.tenant.TenantContext;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TrialLifecycleJob {

    private static final Logger log = LoggerFactory.getLogger(TrialLifecycleJob.class);

    private final SubscriptionRepository subscriptions;
    private final TrialCompanyProcessor processor;

    TrialLifecycleJob(SubscriptionRepository subscriptions, TrialCompanyProcessor processor) {
        this.subscriptions = subscriptions;
        this.processor = processor;
    }

    @Scheduled(cron = "0 0 6 * * *", zone = "${easyescala.zone}")
    public void run() {
        TenantContext.runAsSystem(() -> subscriptions.findCompanyIdsByStatus(SubscriptionStatus.TRIAL)
                .forEach(this::processSafely));
    }

    private void processSafely(UUID companyId) {
        try {
            processor.process(companyId);
        } catch (RuntimeException e) {
            log.error("Trial lifecycle failed for company {}", companyId, e);
        }
    }
}
