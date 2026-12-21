package br.com.easyescala.billing;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record SubscriptionHistoryView(Instant changedAt, UUID changedBy, Map<String, Map<String, Object>> changes,
        String note) {
}
