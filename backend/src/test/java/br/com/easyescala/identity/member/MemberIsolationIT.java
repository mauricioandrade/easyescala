package br.com.easyescala.identity.member;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class MemberIsolationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldTreatMemberOfAnotherCompanyAsMissing() throws Exception {
        var adminA = identity.companyAdmin();
        var adminB = identity.companyAdmin();
        var membershipOfB = TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT id FROM memberships WHERE user_id = ?").param(adminB.userId()).query(UUID.class).single());
        var client = newClient();
        client.login(adminA.email(), IdentityFixture.PASSWORD);

        var list = client.get("/api/v1/members");
        var patch = client.patch("/api/v1/members/" + membershipOfB, "{\"status\":\"INACTIVE\"}");

        assertThat(Json.<List<String>>read(list, "$.content[*].email")).containsExactly(adminA.email());
        assertThat(patch.getResponse().getStatus()).isEqualTo(404);
    }
}
