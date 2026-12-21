package br.com.easyescala.platform.service;

import br.com.easyescala.billing.SubscriptionStatus;

public record PlatformCompanyFilter(SubscriptionStatus status, String text) {
}
