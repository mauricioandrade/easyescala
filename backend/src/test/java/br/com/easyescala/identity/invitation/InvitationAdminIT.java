package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IdentityFixture.CompanyAdmin;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class InvitationAdminIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private CapturingEmailSender mail;

    private CompanyAdmin admin;
    private ApiClient client;

    @BeforeEach
    void setUp() throws Exception {
        admin = identity.companyAdmin();
        client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldCreatePendingInvitationAndSendEmail() throws Exception {
        var email = IdentityFixture.uniqueEmail();

        var created = invite(email, "COMPANY_ADMIN");

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<String>read(created, "$.status")).isEqualTo("PENDING");
        assertThat(Json.<String>read(created, "$.email")).isEqualTo(email);
        assertThat(InvitationTokens.awaitLinkToken(mail, email, 1)).isNotBlank();
        assertThat(auditCount(UUID.fromString(Json.read(created, "$.id")), "invitation.created")).isEqualTo(1);
    }

    @Test
    void shouldListInvitationsOfTheCompanyWithPagination() throws Exception {
        invite(IdentityFixture.uniqueEmail(), "COMPANY_ADMIN");
        invite(IdentityFixture.uniqueEmail(), "COMPANY_ADMIN");

        var page = client.get("/api/v1/invitations?status=PENDING&size=1");

        assertThat(page.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<List<?>>read(page, "$.content")).hasSize(1);
        assertThat(Json.<Integer>read(page, "$.totalElements")).isEqualTo(2);
        assertThat(Json.<Integer>read(page, "$.totalPages")).isEqualTo(2);
    }

    @Test
    void shouldInvalidateOldTokenWhenResending() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var id = UUID.fromString(Json.read(invite(email, "COMPANY_ADMIN"), "$.id"));
        var firstHash = InvitationTokens.awaitHashChange(jdbcClient, id, null);

        var resent = client.post("/api/v1/invitations/" + id + "/resend", "");

        assertThat(resent.getResponse().getStatus()).isEqualTo(200);
        var secondHash = InvitationTokens.awaitHashChange(jdbcClient, id, firstHash);
        assertThat(secondHash).isNotEqualTo(firstHash);
        assertThat(InvitationTokens.awaitLinkToken(mail, email, 2)).isNotBlank();
    }

    @Test
    void shouldRevokePendingInvitation() throws Exception {
        var id = Json.<String>read(invite(IdentityFixture.uniqueEmail(), "COMPANY_ADMIN"), "$.id");

        var revoked = client.delete("/api/v1/invitations/" + id);
        var again = client.delete("/api/v1/invitations/" + id);
        var resend = client.post("/api/v1/invitations/" + id + "/resend", "");

        assertThat(revoked.getResponse().getStatus()).isEqualTo(204);
        assertThat(status(UUID.fromString(id))).isEqualTo("REVOKED");
        assertThat(again.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(resend, "$.type")).endsWith("/invitation-not-pending");
    }

    @Test
    void shouldRejectSecondPendingInvitationForSameEmail() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        invite(email, "COMPANY_ADMIN");

        var duplicate = invite(email.toUpperCase(), "COMPANY_ADMIN");

        assertThat(duplicate.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(duplicate, "$.type")).endsWith("/invitation-pending");
    }

    @Test
    void shouldRejectInvitationForExistingMember() throws Exception {
        var response = invite(admin.email(), "COMPANY_ADMIN");

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/already-member");
    }

    @Test
    void shouldRejectEmployeeRoleOnAdminInvitations() throws Exception {
        var response = invite(IdentityFixture.uniqueEmail(), Role.EMPLOYEE.name());

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/role-not-allowed");
    }

    @Test
    void shouldRejectInvalidBody() throws Exception {
        var response = client.post("/api/v1/invitations", "{\"name\":\"\",\"email\":\"x\",\"role\":null}");

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
    }

    private org.springframework.test.web.servlet.MvcResult invite(String email, String role) throws Exception {
        return client.post("/api/v1/invitations",
                "{\"name\":\"Joana Souza\",\"email\":\"%s\",\"role\":\"%s\"}".formatted(email, role));
    }

    private String status(UUID id) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT status FROM invitations WHERE id = ?").param(id)
                .query(String.class).single());
    }

    private long auditCount(UUID target, String type) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT count(*) FROM audit_events WHERE target_id = ? AND type = ?")
                .params(target, type).query(Long.class).single());
    }
}
