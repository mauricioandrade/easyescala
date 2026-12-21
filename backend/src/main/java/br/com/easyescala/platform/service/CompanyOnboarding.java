package br.com.easyescala.platform.service;

import br.com.easyescala.billing.SubscriptionService.TrialRequest;
import br.com.easyescala.company.NewCompany;

public record CompanyOnboarding(NewCompany company, TrialRequest trial, FirstAdmin admin) {

    public record FirstAdmin(String name, String email) {
    }
}
