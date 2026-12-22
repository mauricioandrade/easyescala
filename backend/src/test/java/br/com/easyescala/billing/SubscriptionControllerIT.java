package br.com.easyescala.billing;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.WorkforceSql;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class SubscriptionControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private SubscriptionService subscriptionService;
    @Autowired
    private JdbcClient jdbcClient;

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

    @ParameterizedTest
    @CsvSource({"9, true", "8, false"})
    void shouldWarnWhenActiveEmployeesReachNinetyPercent(int active, boolean expectedNearLimit) throws Exception {
        var client = adminWithEmployees(active);

        var response = client.get("/api/v1/subscription");

        assertThat(Json.<Integer>read(response, "$.activeEmployees")).isEqualTo(active);
        assertThat(Json.<Boolean>read(response, "$.nearEmployeeLimit")).isEqualTo(expectedNearLimit);
    }

    @Test
    void shouldLetManagerReadSubscription() throws Exception {
        var admin = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 30);
        var email = IdentityFixture.uniqueEmail();
        identity.grant(admin.companyId(), identity.member(email).getId(), Role.MANAGER);
        var manager = newClient();
        manager.login(email, IdentityFixture.PASSWORD);

        assertThat(manager.get("/api/v1/subscription").getResponse().getStatus()).isEqualTo(200);
    }

    private ApiClient adminWithEmployees(int active) throws Exception {
        var admin = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 30);
        BillingTestSupport.changeLimit(subscriptionService, admin.companyId(), 10);
        var workforce = new WorkforceSql(jdbcClient);
        workforce.insertEmployees(admin.companyId(), workforce.anyDepartmentOf(admin.companyId()), active);
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);
        return client;
    }
}
