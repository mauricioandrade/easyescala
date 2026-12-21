package br.com.easyescala.shared.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.IntegrationTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;

class AuditLogIT extends IntegrationTest {

    @Autowired
    private AuditLog auditLog;

    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldRecordEventWithCompanyAndActorFromContext() {
        var company = UUID.randomUUID();
        var user = UUID.randomUUID();
        var target = UUID.randomUUID();
        TenantContext.set(AccessScope.companyAdmin(user, company));

        auditLog.record(AuditEntry.of("invitation.created", target, Map.of("email", "m***@x.com")));

        var row = jdbcClient.sql("SELECT company_id, actor_user_id, payload->>'email' AS email FROM audit_events WHERE target_id = ?")
                .param(target).query().singleRow();
        assertThat(row).containsEntry("company_id", company).containsEntry("actor_user_id", user)
                .containsEntry("email", "m***@x.com");
    }

    @Test
    void shouldHideEventsOfAnotherCompanyWhenReading() {
        var target = UUID.randomUUID();
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), UUID.randomUUID()));
        auditLog.record(AuditEntry.of("member.deactivated", target, Map.of()));
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), UUID.randomUUID()));

        var visible = jdbcClient.sql("SELECT count(*) FROM audit_events WHERE target_id = ?").param(target)
                .query(Long.class).single();

        assertThat(visible).isZero();
    }

    @Test
    void shouldRejectInsertForAnotherCompanyWhenNotSystem() {
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), UUID.randomUUID()));
        var entry = AuditEntry.of("x", UUID.randomUUID(), Map.of()).forCompany(UUID.randomUUID());

        assertThatThrownBy(() -> auditLog.record(entry)).isInstanceOf(DataAccessException.class);
    }

    @Test
    void shouldRefuseUpdateAndDeleteForApplicationRole() {
        TenantContext.runAsSystem(() -> auditLog.record(AuditEntry.of("x", UUID.randomUUID(), Map.of())));

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> jdbcClient.sql("UPDATE audit_events SET type = 'y'").update()))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> jdbcClient.sql("DELETE FROM audit_events").update()))
                .isInstanceOf(DataAccessException.class);
    }
}
