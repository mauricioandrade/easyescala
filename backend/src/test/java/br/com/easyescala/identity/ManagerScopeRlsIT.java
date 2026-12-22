package br.com.easyescala.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IntegrationTest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class ManagerScopeRlsIT extends IntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldHideManagerScopesOfAnotherCompany() {
        var adminA = identity.companyAdmin();
        var adminB = identity.companyAdmin();
        grantScopeAsSystem(adminB.companyId());
        TenantContext.set(AccessScope.companyAdmin(adminA.userId(), adminA.companyId()));

        var visible = jdbcClient.sql("SELECT count(*) FROM manager_scopes WHERE company_id = ?")
                .param(adminB.companyId()).query(Long.class).single();

        assertThat(visible).isZero();
    }

    private void grantScopeAsSystem(UUID companyId) {
        var user = identity.member(IdentityFixture.uniqueEmail());
        identity.grant(companyId, user.getId(), Role.MANAGER);
        TenantContext.runAsSystem(() -> jdbcClient.sql("""
                INSERT INTO manager_scopes (membership_id, department_id, company_id, created_at)
                SELECT m.id, d.id, m.company_id, ? FROM memberships m
                JOIN departments d ON d.company_id = m.company_id
                WHERE m.user_id = ? AND m.company_id = ?
                """).params(Timestamp.from(Instant.now()), user.getId(), companyId).update());
    }
}
