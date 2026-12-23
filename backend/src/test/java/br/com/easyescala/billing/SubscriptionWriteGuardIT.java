package br.com.easyescala.billing;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SubscriptionWriteGuardIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private SubscriptionService subscriptionService;

    private ApiClient client;

    @BeforeEach
    void setUp() throws Exception {
        var admin = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 30);
        BillingTestSupport.changeStatus(subscriptionService, admin.companyId(), SubscriptionStatus.SUSPENDED);
        client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldRefuseWritesWithClearMessageWhenSubscriptionIsSuspended() throws Exception {
        var response = client.post("/api/v1/invitations",
                "{\"name\":\"Joana\",\"email\":\"%s\",\"role\":\"COMPANY_ADMIN\"}"
                        .formatted(IdentityFixture.uniqueEmail()));

        assertThat(response.getResponse().getStatus()).isEqualTo(403);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/subscription-suspended");
        assertThat(Json.<String>read(response, "$.detail")).isEqualTo("Assinatura suspensa. Fale com o suporte.");
    }

    @Test
    void shouldKeepReadsWorkingWhenSubscriptionIsSuspended() throws Exception {
        assertThat(client.get("/api/v1/invitations").getResponse().getStatus()).isEqualTo(200);
        assertThat(client.get("/api/v1/subscription").getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldKeepLogoutAndMarkNotificationReadAvailable() throws Exception {
        var markRead = client.post("/api/v1/notifications/" + UUID.randomUUID() + "/read", "");
        var logout = client.post("/api/v1/auth/logout", "");

        assertThat(markRead.getResponse().getStatus()).isNotEqualTo(403);
        assertThat(logout.getResponse().getStatus()).isEqualTo(204);
    }
}
