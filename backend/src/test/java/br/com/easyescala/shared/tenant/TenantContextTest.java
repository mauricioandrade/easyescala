package br.com.easyescala.shared.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class TenantContextTest {

    private static final UUID USER = UUID.randomUUID();
    private static final UUID COMPANY = UUID.randomUUID();

    @AfterEach
    void tearDown() {
        TenantContext.clear();
        TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    void shouldExposeCompanyAndUserWhenScopeIsSet() {
        TenantContext.set(AccessScope.companyAdmin(USER, COMPANY));

        var companyId = TenantContext.companyId();

        assertThat(companyId).contains(COMPANY);
        assertThat(TenantContext.userId()).contains(USER);
        assertThat(TenantContext.isRlsBypassed()).isFalse();
    }

    @Test
    void shouldBypassRlsWhenScopeIsPlatformAdmin() {
        TenantContext.set(AccessScope.platformAdmin(USER));

        var bypassed = TenantContext.isRlsBypassed();

        assertThat(bypassed).isTrue();
        assertThat(TenantContext.companyId()).isEmpty();
    }

    @Test
    void shouldBypassOnlyInsideRunAsSystemAndRestoreAfterwards() {
        TenantContext.set(AccessScope.companyAdmin(USER, COMPANY));

        var insideBypass = TenantContext.runAsSystem(TenantContext::isRlsBypassed);

        assertThat(insideBypass).isTrue();
        assertThat(TenantContext.isRlsBypassed()).isFalse();
        assertThat(TenantContext.companyId()).contains(COMPANY);
    }

    @Test
    void shouldRestoreStateWhenSystemWorkThrows() {
        Runnable failingWork = () -> {
            throw new IllegalArgumentException("boom");
        };

        assertThatThrownBy(() -> TenantContext.runAsSystem(failingWork)).isInstanceOf(IllegalArgumentException.class);

        assertThat(TenantContext.isRlsBypassed()).isFalse();
    }

    @Test
    void shouldRefuseRunAsSystemWhenTransactionIsActive() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> 1)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldBeEmptyWhenCleared() {
        TenantContext.set(AccessScope.companyAdmin(USER, COMPANY));

        TenantContext.clear();

        assertThat(TenantContext.scope()).isEmpty();
        assertThat(TenantContext.isRlsBypassed()).isFalse();
    }
}
