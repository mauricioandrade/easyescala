package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IdentityFixture.CompanyAdmin;
import br.com.easyescala.support.InvitationFixture;
import br.com.easyescala.support.Json;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class InvitationFlowIT extends ApiIntegrationTest {

    private static final String NEW_PASSWORD = "pitanga-madura-no-pe";

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private InvitationFixture invitations;

    @Autowired
    private JdbcClient jdbcClient;

    private CompanyAdmin admin;

    @BeforeEach
    void setUp() {
        admin = identity.companyAdmin();
    }

    @Test
    void shouldShowOnlyCompanyAndInviteeInPreview() throws Exception {
        var token = invitations.inviteAndReadToken(admin.companyId(), IdentityFixture.uniqueEmail());

        var preview = newClient().get("/api/v1/public/invitations/" + token);

        assertThat(preview.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<Map<String, Object>>read(preview, "$"))
                .containsOnlyKeys("companyName", "inviteeName", "existingAccount", "termsVersion", "privacyVersion")
                .containsEntry("companyName", "Posto Teste")
                .containsEntry("inviteeName", "Joana Souza")
                .containsEntry("existingAccount", false);
    }

    @Test
    void shouldCreateAccountAcceptTermsAndLogInWhenAccepting() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var token = invitations.inviteAndReadToken(admin.companyId(), email);
        var client = newClient();

        var accepted = client.post("/api/v1/public/invitations/" + token + "/accept", body(NEW_PASSWORD, true, "2026-12"));
        var secondUse = newClient().post("/api/v1/public/invitations/" + token + "/accept", body(NEW_PASSWORD, true, "2026-12"));

        assertThat(accepted.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(accepted, "$.activeCompanyId")).isEqualTo(admin.companyId().toString());
        assertThat(Json.<String>read(accepted, "$.memberships[0].role")).isEqualTo("COMPANY_ADMIN");
        assertThat(client.get("/api/v1/invitations").getResponse().getStatus()).isEqualTo(200);
        assertThat(secondUse.getResponse().getStatus()).isEqualTo(404);
        assertThat(termsVersionsOf(email)).isEqualTo("2026-12/2026-12");
        assertThat(newClient().login(email, NEW_PASSWORD).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldAnswerGoneWhenInvitationIsExpired() throws Exception {
        var token = invitations.inviteAndReadToken(admin.companyId(), IdentityFixture.uniqueEmail());
        clock.advance(Duration.ofHours(73));

        var preview = newClient().get("/api/v1/public/invitations/" + token);
        var accept = newClient().post("/api/v1/public/invitations/" + token + "/accept", body(NEW_PASSWORD, true, "2026-12"));

        assertThat(preview.getResponse().getStatus()).isEqualTo(410);
        assertThat(Json.<String>read(preview, "$.type")).endsWith("/invitation-expired");
        assertThat(accept.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldRequireTermsAndCurrentVersions() throws Exception {
        var token = invitations.inviteAndReadToken(admin.companyId(), IdentityFixture.uniqueEmail());
        var client = newClient();

        var notAccepted = client.post("/api/v1/public/invitations/" + token + "/accept", body(NEW_PASSWORD, false, "2026-12"));
        var outdated = client.post("/api/v1/public/invitations/" + token + "/accept", body(NEW_PASSWORD, true, "2025-01"));

        assertThat(notAccepted.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(notAccepted, "$.type")).endsWith("/terms-not-accepted");
        assertThat(Json.<String>read(outdated, "$.type")).endsWith("/outdated-terms-version");
    }

    @Test
    void shouldRejectWeakPasswordAndKeepInvitationUsable() throws Exception {
        var token = invitations.inviteAndReadToken(admin.companyId(), IdentityFixture.uniqueEmail());
        var client = newClient();

        var weak = client.post("/api/v1/public/invitations/" + token + "/accept", body("password123", true, "2026-12"));

        assertThat(weak.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(weak, "$.type")).endsWith("/weak-password");
        assertThat(client.get("/api/v1/public/invitations/" + token).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldAnswerNotFoundForUnknownToken() throws Exception {
        var response = newClient().get("/api/v1/public/invitations/nao-existe");

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/invitation-invalid");
    }

    private String termsVersionsOf(String email) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("""
                SELECT t.terms_version || '/' || t.privacy_version FROM terms_acceptances t
                JOIN users u ON u.id = t.user_id WHERE u.email = ?
                """).param(email).query(String.class).single());
    }

    private static String body(String password, boolean acceptTerms, String version) {
        return "{\"password\":\"%s\",\"acceptTerms\":%s,\"termsVersion\":\"%s\",\"privacyVersion\":\"%s\"}"
                .formatted(password, acceptTerms, version, version);
    }
}
