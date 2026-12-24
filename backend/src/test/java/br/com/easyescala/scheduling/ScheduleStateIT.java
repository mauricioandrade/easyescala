package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.BillingTestSupport;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class ScheduleStateIT extends ScheduleIntegrationTest {

    @Autowired
    private SubscriptionService subscriptions;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldTellMissingRepeatedAndOutOfRangeSchedulesApart() throws Exception {
        var missing = ScheduleApi.get(admin, pista, FEBRUARY);
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var repeated = ScheduleApi.generate(admin, pista, FEBRUARY);
        var tooFar = ScheduleApi.generate(admin, pista, "2029-02");
        var invalid = ScheduleApi.generate(admin, pista, "2027-13");

        assertProblem(missing, 404, "/schedule-not-generated");
        assertProblem(repeated, 409, "/schedule-exists");
        assertProblem(tooFar, 422, "/month-out-of-range");
        assertThat(invalid.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldKeepScheduleVisibleButReadOnlyWhenSubscriptionIsSuspended() throws Exception {
        ScheduleApi.generate(admin, pista, FEBRUARY);
        BillingTestSupport.startTrial(subscriptions, owner.companyId(), 30);
        BillingTestSupport.changeStatus(subscriptions, owner.companyId(), SubscriptionStatus.SUSPENDED);

        var refused = ScheduleApi.generate(admin, pista, "2027-03");
        var visible = ScheduleApi.get(admin, pista, FEBRUARY);

        assertProblem(refused, 403, "/subscription-suspended");
        assertThat(visible.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRefuseToRegeneratePublishedSchedule() throws Exception {
        var ana = employee("Ana", TODAY);
        ScheduleApi.generate(admin, pista, FEBRUARY);
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("UPDATE monthly_schedules SET status = 'PUBLISHED', published_at = now(), published_by = ? "
                    + "WHERE department_id = ?").params(owner.userId(), pista).update();
        });

        var result = ScheduleApi.regenerate(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"", ana);
        var grid = ScheduleApi.get(admin, pista, FEBRUARY);

        assertProblem(result, 409, "/schedule-published");
        assertThat(Json.<String>read(grid, "$.publishedBy")).isEqualTo(owner.userId().toString());
    }

    private static void assertProblem(MvcResult result, int status, String type) {
        assertThat(result.getResponse().getStatus()).isEqualTo(status);
        assertThat(Json.<String>read(result, "$.type")).endsWith(type);
    }
}
