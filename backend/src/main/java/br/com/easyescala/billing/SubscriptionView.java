package br.com.easyescala.billing;

import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionView(UUID companyId, String plan, int maxActiveEmployees, SubscriptionStatus status,
        LocalDate trialEndsOn, Integer trialDaysLeft, long version) {
}
