package br.com.easyescala.billing;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SubscriptionControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private SubscriptionService subscriptionService;

    @Test
    void shouldShowOwnSubscriptionWithTrialDaysLeft() throws Exception {
        var adminA = identity.companyAdmin();
        var adminB = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, adminA.companyId(), 30);
        BillingTestSupport.startTrial(subscriptionService, adminB.companyId(), 10);
        var client = newClient();
        client.login(adminA.email(), IdentityFixture.PASSWORD);

        var today = client.get("/api/v1/subscription");
        clock.advance(Duration.ofDays(3));
        var threeDaysLater = client.get("/api/v1/subscription");

        assertThat(today.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(today, "$.status")).isEqualTo("TRIAL");
        assertThat(Json.<Integer>read(today, "$.trialDaysLeft")).isEqualTo(30);
        assertThat(Json.<Integer>read(today, "$.maxActiveEmployees")).isEqualTo(25);
        assertThat(Json.<Integer>read(threeDaysLater, "$.trialDaysLeft")).isEqualTo(27);
    }

    @Test
    void shouldReturnNotFoundWhenCompanyHasNoSubscription() throws Exception {
        var admin = identity.companyAdmin();
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);

        assertThat(client.get("/api/v1/subscription").getResponse().getStatus()).isEqualTo(404);
    }
}
