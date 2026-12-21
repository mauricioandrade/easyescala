package br.com.easyescala.notification;

import br.com.easyescala.notification.data.Notification;
import br.com.easyescala.notification.data.Notification.Content;
import br.com.easyescala.notification.data.NotificationRepository;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notifications;
    private final Clock clock;

    NotificationService(NotificationRepository notifications, Clock clock) {
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional
    public NotificationView notify(NewNotification notification) {
        var content = new Content(notification.companyId(), notification.userId(), notification.type(),
                notification.title(), notification.body());
        return NotificationView.from(notifications.save(new Notification(content, clock.instant())));
    }

    @Transactional(readOnly = true)
    public boolean alreadySent(NewNotification notification) {
        return notifications.existsByCompanyIdAndUserIdAndTypeAndTitle(notification.companyId(), notification.userId(),
                notification.type(), notification.title());
    }

    @Transactional(readOnly = true)
    public Page<NotificationView> listFor(UUID userId, boolean unreadOnly, Pageable pageable) {
        var page = unreadOnly
                ? notifications.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(userId, pageable)
                : notifications.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return page.map(NotificationView::from);
    }

    @Transactional
    public void markRead(UUID notificationId, UUID userId) {
        var notification = notifications.findByIdAndUserId(notificationId, userId).orElseThrow(NotFoundException::new);
        notification.markRead(clock.instant());
    }
}
