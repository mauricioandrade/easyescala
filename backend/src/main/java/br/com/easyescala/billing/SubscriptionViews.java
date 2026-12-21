package br.com.easyescala.billing;

import br.com.easyescala.billing.data.Subscription;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
class SubscriptionViews {

    private final Clock clock;

    SubscriptionViews(Clock clock) {
        this.clock = clock;
    }

    SubscriptionView toView(Subscription subscription) {
        Integer daysLeft = null;
        if (subscription.getStatus() == SubscriptionStatus.TRIAL && subscription.getTrialEndsOn() != null) {
            daysLeft = (int) Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(clock), subscription.getTrialEndsOn()));
        }
        return new SubscriptionView(subscription.getCompanyId(), subscription.getPlan(),
                subscription.getMaxActiveEmployees(), subscription.getStatus(), subscription.getTrialEndsOn(), daysLeft,
                subscription.getVersion());
    }
}
