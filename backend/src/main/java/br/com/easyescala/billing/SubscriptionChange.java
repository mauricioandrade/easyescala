package br.com.easyescala.billing;

import java.time.LocalDate;

public record SubscriptionChange(String plan, Integer maxActiveEmployees, LocalDate trialEndsOn,
        SubscriptionStatus status) {
}
