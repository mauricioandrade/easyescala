package br.com.easyescala.notification;

import br.com.easyescala.notification.data.Notification;
import java.time.Instant;
import java.util.UUID;

public record NotificationView(UUID id, String type, String title, String body, Instant createdAt, Instant readAt) {

    static NotificationView from(Notification notification) {
        return new NotificationView(notification.getId(), notification.getType(), notification.getTitle(),
                notification.getBody(), notification.getCreatedAt(), notification.getReadAt());
    }
}
