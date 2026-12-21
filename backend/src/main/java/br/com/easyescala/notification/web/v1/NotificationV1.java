package br.com.easyescala.notification.web.v1;

import br.com.easyescala.notification.NotificationView;
import java.time.Instant;
import java.util.UUID;

public record NotificationV1(UUID id, String type, String title, String body, Instant createdAt, Instant readAt) {

    static NotificationV1 from(NotificationView view) {
        return new NotificationV1(view.id(), view.type(), view.title(), view.body(), view.createdAt(), view.readAt());
    }
}
