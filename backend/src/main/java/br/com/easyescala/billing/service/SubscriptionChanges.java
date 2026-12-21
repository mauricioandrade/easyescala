package br.com.easyescala.billing.service;

import br.com.easyescala.billing.SubscriptionChange;
import br.com.easyescala.billing.data.Subscription;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class SubscriptionChanges {

    private SubscriptionChanges() {
    }

    public static Map<String, Map<String, Object>> apply(Subscription subscription, SubscriptionChange change) {
        var changes = new LinkedHashMap<String, Map<String, Object>>();
        if (change.plan() != null && !change.plan().equals(subscription.getPlan())) {
            changes.put("plan", diff(subscription.getPlan(), change.plan()));
            subscription.changePlan(change.plan());
        }
        var newLimit = change.maxActiveEmployees();
        if (newLimit != null && newLimit != subscription.getMaxActiveEmployees()) {
            changes.put("maxActiveEmployees", diff(subscription.getMaxActiveEmployees(), change.maxActiveEmployees()));
            subscription.changeMaxActiveEmployees(change.maxActiveEmployees());
        }
        if (change.trialEndsOn() != null && !change.trialEndsOn().equals(subscription.getTrialEndsOn())) {
            var previousEnd = Objects.toString(subscription.getTrialEndsOn(), null);
            changes.put("trialEndsOn", diff(previousEnd, change.trialEndsOn().toString()));
            subscription.changeTrialEndsOn(change.trialEndsOn());
        }
        if (change.status() != null && change.status() != subscription.getStatus()) {
            changes.put("status", diff(subscription.getStatus().name(), change.status().name()));
            subscription.changeStatus(change.status());
        }
        return changes;
    }

    public static Map<String, Object> diff(Object from, Object to) {
        var value = new HashMap<String, Object>();
        value.put("from", from);
        value.put("to", to);
        return value;
    }
}
