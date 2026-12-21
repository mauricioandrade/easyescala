package br.com.easyescala.billing.web.v1;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.SubscriptionView;
import java.time.LocalDate;

public record SubscriptionV1(SubscriptionStatus status, String plan, int maxActiveEmployees, LocalDate trialEndsOn,
        Integer trialDaysLeft) {

    static SubscriptionV1 from(SubscriptionView view) {
        return new SubscriptionV1(view.status(), view.plan(), view.maxActiveEmployees(), view.trialEndsOn(),
                view.trialDaysLeft());
    }
}
