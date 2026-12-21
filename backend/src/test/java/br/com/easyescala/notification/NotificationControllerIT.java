package br.com.easyescala.notification;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class NotificationControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private NotificationService notificationService;

    @Test
    void shouldListUnreadAndMarkAsRead() throws Exception {
        var admin = identity.companyAdmin();
        var id = notify(admin.companyId(), admin.userId(), "Aviso de teste");
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);

        var unread = client.get("/api/v1/notifications?unread=true");
        var read = client.post("/api/v1/notifications/" + id + "/read", "");
        var afterRead = client.get("/api/v1/notifications?unread=true");
        var all = client.get("/api/v1/notifications");

        assertThat(Json.<List<String>>read(unread, "$.content[*].title")).containsExactly("Aviso de teste");
        assertThat(read.getResponse().getStatus()).isEqualTo(204);
        assertThat(Json.<List<?>>read(afterRead, "$.content")).isEmpty();
        assertThat(Json.<List<?>>read(all, "$.content[?(@.readAt != null)]")).hasSize(1);
    }

    @Test
    void shouldAnswerNotFoundForNotificationOfAnotherUserOrCompany() throws Exception {
        var admin = identity.companyAdmin();
        var otherAdmin = identity.companyAdmin();
        var ofOtherCompany = notify(otherAdmin.companyId(), otherAdmin.userId(), "Da outra empresa");
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);

        var response = client.post("/api/v1/notifications/" + ofOtherCompany + "/read", "");
        var list = client.get("/api/v1/notifications");

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
        assertThat(Json.<List<?>>read(list, "$.content")).isEmpty();
    }

    private UUID notify(UUID companyId, UUID userId, String title) {
        return TenantContext.runAsSystem(() -> notificationService.notify(
                new NewNotification(companyId, userId, "TRIAL_ENDING", title, "Corpo"))).id();
    }
}
