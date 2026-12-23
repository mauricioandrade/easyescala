package br.com.easyescala.billing.web.v1;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.billing.SubscriptionView;
import java.time.LocalDate;

public record SubscriptionV1(SubscriptionStatus status, String plan, int maxActiveEmployees, LocalDate trialEndsOn,
        Integer trialDaysLeft, long activeEmployees, boolean nearEmployeeLimit) {

    private static final int NEAR_LIMIT_PERCENT = 90;
    private static final int HUNDRED_PERCENT = 100;

    static SubscriptionV1 from(SubscriptionView view, long activeEmployees) {
        var isNearLimit = activeEmployees * HUNDRED_PERCENT >= (long) view.maxActiveEmployees() * NEAR_LIMIT_PERCENT;
        return new SubscriptionV1(view.status(), view.plan(), view.maxActiveEmployees(), view.trialEndsOn(),
                view.trialDaysLeft(), activeEmployees, isNearLimit);
    }
}
