package br.com.easyescala.platform.web.v1;

import br.com.easyescala.platform.service.PlatformSubscriptionService.HistoryEntry;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record SubscriptionChangeV1(Instant changedAt, UUID changedBy, String changedByName,
        Map<String, Map<String, Object>> changes, String note) {

    static SubscriptionChangeV1 from(HistoryEntry entry) {
        var change = entry.change();
        return new SubscriptionChangeV1(change.changedAt(), change.changedBy(), entry.changedByName(), change.changes(),
                change.note());
    }
}
