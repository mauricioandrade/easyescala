package br.com.easyescala.billing;

public enum SubscriptionStatus {
    TRIAL,
    ACTIVE,
    PAST_DUE,
    SUSPENDED,
    CANCELLED;

    public boolean isReadOnly() {
        return this == SUSPENDED || this == CANCELLED;
    }
}
