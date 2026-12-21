package br.com.easyescala.billing;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.service.TrialLifecycleJob;
import br.com.easyescala.shared.events.FailedEventResubmitter;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IntegrationTest;
import br.com.easyescala.support.MutableClock;
import java.time.Duration;
import java.util.UUID;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.simple.JdbcClient;

class TrialLifecycleIT extends IntegrationTest {

    @Autowired
    private TrialLifecycleJob job;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private CapturingEmailSender mail;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private MutableClock clock;

    @Autowired
    private FailedEventResubmitter resubmitter;

    @AfterEach
    void resetClock() {
        clock.reset();
    }

    @Test
    void shouldWarnEachActiveAdminOnlyOnceWhenJobRunsTwice() {
        var admin = identity.companyAdmin();
        var secondAdminEmail = IdentityFixture.uniqueEmail();
        var secondAdmin = identity.member(secondAdminEmail);
        identity.grant(admin.companyId(), secondAdmin.getId(), Role.COMPANY_ADMIN);
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 7);

        job.run();
        job.run();

        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> notificationsOf(secondAdmin.getId()) == 1
                && notificationsOf(admin.userId()) == 1);
        assertThat(mail.sentTo(admin.email())).singleElement()
                .satisfies(message -> assertThat(message.subject()).isEqualTo("Faltam 7 dias para o fim do teste grátis"));
        assertThat(mail.sentTo(secondAdminEmail)).hasSize(1);
    }

    @Test
    void shouldWarnEachAdminOnceWhenFailedWarningIsResubmitted() {
        var admin = identity.companyAdmin();
        var secondAdminEmail = IdentityFixture.uniqueEmail();
        var secondAdmin = identity.member(secondAdminEmail);
        identity.grant(admin.companyId(), secondAdmin.getId(), Role.COMPANY_ADMIN);
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 7);
        mail.failNextTo(secondAdminEmail);
        job.run();
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> failedWarnings(admin.companyId()) == 1);

        resubmitter.resubmitOlderThan(Duration.ZERO);

        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> notificationsOf(secondAdmin.getId()) == 1
                && failedWarnings(admin.companyId()) == 0);
        assertThat(notificationsOf(admin.userId())).isEqualTo(1);
        assertThat(mail.sentTo(admin.email())).hasSize(1);
        assertThat(mail.sentTo(secondAdminEmail)).hasSize(1);
    }

    @Test
    void shouldSuspendOnTheDayAfterTrialEndsAndRecordSystemHistory() {
        var admin = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 5);
        var active = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, active.companyId(), 5);
        BillingTestSupport.changeStatus(subscriptionService, active.companyId(), SubscriptionStatus.ACTIVE);
        clock.advance(Duration.ofDays(5));
        job.run();
        var stillTrial = status(admin.companyId());

        clock.advance(Duration.ofDays(1));
        job.run();

        assertThat(stillTrial).isEqualTo(SubscriptionStatus.TRIAL);
        assertThat(status(admin.companyId())).isEqualTo(SubscriptionStatus.SUSPENDED);
        assertThat(status(active.companyId())).isEqualTo(SubscriptionStatus.ACTIVE);
        var latest = TenantContext.runAsSystem(() -> subscriptionService.history(admin.companyId(), PageRequest.of(0, 1)))
                .getContent().getFirst();
        assertThat(latest.changedBy()).isNull();
        assertThat(latest.changes().get("status")).containsEntry("to", "SUSPENDED");
    }

    private SubscriptionStatus status(UUID companyId) {
        return TenantContext.runAsSystem(() -> subscriptionService.findForCompany(companyId)).orElseThrow().status();
    }

    private long notificationsOf(UUID userId) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT count(*) FROM notifications WHERE user_id = ?")
                .param(userId).query(Long.class).single());
    }

    private int failedWarnings(UUID companyId) {
        return jdbcClient.sql("""
                        SELECT count(*) FROM event_publication
                        WHERE status = 'FAILED' AND completion_date IS NULL AND serialized_event LIKE ?""")
                .param("%" + companyId + "%").query(Integer.class).single();
    }
}
