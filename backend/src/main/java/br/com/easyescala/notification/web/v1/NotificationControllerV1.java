package br.com.easyescala.notification.web.v1;

import br.com.easyescala.notification.NotificationService;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationControllerV1 {

    private final NotificationService notificationService;

    NotificationControllerV1(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    PageResponse<NotificationV1> list(@RequestParam(defaultValue = "false") boolean unread, Pageable pageable) {
        return PageResponse.from(notificationService.listFor(currentUser(), unread, pageable), NotificationV1::from);
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markRead(@PathVariable UUID id) {
        notificationService.markRead(id, currentUser());
    }

    private static UUID currentUser() {
        return TenantContext.scope().orElseThrow().userId();
    }
}
