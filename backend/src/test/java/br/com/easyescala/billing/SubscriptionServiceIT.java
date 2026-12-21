package br.com.easyescala.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.billing.SubscriptionService.ChangeContext;
import br.com.easyescala.billing.SubscriptionService.TrialRequest;
import br.com.easyescala.company.CompanyService;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IntegrationTest;
import br.com.easyescala.support.MutableClock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class SubscriptionServiceIT extends IntegrationTest {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private MutableClock clock;

    @Test
    void shouldStartTrialEndingAfterTheGivenDays() {
        var companyId = CompanyFixture.create(companyService).id();

        var trial = TenantContext.runAsSystem(() -> subscriptionService.startTrial(companyId,
                new TrialRequest("Básico", 25, 30), null));

        assertThat(trial.status()).isEqualTo(SubscriptionStatus.TRIAL);
        assertThat(trial.trialEndsOn()).isEqualTo(LocalDate.now(clock).plusDays(30));
        assertThat(trial.trialDaysLeft()).isEqualTo(30);
        assertThat(trial.maxActiveEmployees()).isEqualTo(25);
    }

    @Test
    void shouldRecordHistoryWithAuthorAndNoteWhenChanging() {
        var companyId = CompanyFixture.create(companyService).id();
        var actor = identity.platformAdmin(IdentityFixture.uniqueEmail()).getId();
        TenantContext.runAsSystem(() -> subscriptionService.startTrial(companyId, new TrialRequest("Básico", 25, 30), actor));

        var changed = TenantContext.runAsSystem(() -> subscriptionService.change(companyId,
                new SubscriptionChange("Pro", 50, null, SubscriptionStatus.ACTIVE),
                new ChangeContext(actor, "Cliente assinou o plano Pro", null)));

        var history = TenantContext.runAsSystem(() -> subscriptionService.history(companyId, PageRequest.of(0, 10)));
        assertThat(changed.status()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(changed.trialDaysLeft()).isNull();
        assertThat(history.getTotalElements()).isEqualTo(2);
        var latest = history.getContent().getFirst();
        assertThat(latest.changedBy()).isEqualTo(actor);
        assertThat(latest.note()).isEqualTo("Cliente assinou o plano Pro");
        assertThat(latest.changes()).containsOnlyKeys("plan", "maxActiveEmployees", "status");
        assertThat(latest.changes().get("status")).containsEntry("from", "TRIAL").containsEntry("to", "ACTIVE");
        assertThat(latest.changes().get("maxActiveEmployees")).containsEntry("from", 25).containsEntry("to", 50);
    }

    @Test
    void shouldRejectChangeWhenVersionIsStale() {
        var companyId = CompanyFixture.create(companyService).id();
        var trial = TenantContext.runAsSystem(() -> subscriptionService.startTrial(companyId, new TrialRequest("Básico", 25, 30), null));
        TenantContext.runAsSystem(() -> subscriptionService.change(companyId,
                new SubscriptionChange("Pro", null, null, null), new ChangeContext(null, "Troca de plano", trial.version())));

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> subscriptionService.change(companyId,
                new SubscriptionChange(null, 10, null, null), new ChangeContext(null, "Outra troca", trial.version()))))
                .isInstanceOfSatisfying(BusinessException.class, error -> assertThat(error.type()).isEqualTo("stale-version"));
    }

    @Test
    void shouldNotRecordHistoryWhenNothingChanges() {
        var companyId = CompanyFixture.create(companyService).id();
        TenantContext.runAsSystem(() -> subscriptionService.startTrial(companyId, new TrialRequest("Básico", 25, 30), null));

        TenantContext.runAsSystem(() -> subscriptionService.change(companyId,
                new SubscriptionChange("Básico", 25, null, SubscriptionStatus.TRIAL), new ChangeContext(null, "Nada", null)));

        assertThat(TenantContext.runAsSystem(() -> subscriptionService.history(companyId, PageRequest.of(0, 10)))
                .getTotalElements()).isEqualTo(1);
        assertThat(TenantContext.runAsSystem(() -> subscriptionService.isReadOnly(companyId))).isFalse();
        assertThat(TenantContext.runAsSystem(() -> subscriptionService.isReadOnly(UUID.randomUUID()))).isFalse();
    }
}
