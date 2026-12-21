package br.com.easyescala.platform;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class PlatformAdminInvitationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private CapturingEmailSender mail;

    private ApiClient client;

    @BeforeEach
    void setUp() throws Exception {
        client = PlatformApi.loginAsPlatformAdmin(identity, newClient());
    }

    @Test
    void shouldSendNewEmailWhenResendingFirstAdminInvitation() throws Exception {
        var adminEmail = IdentityFixture.uniqueEmail();
        var id = PlatformApi.createdId(client.post(PlatformApi.COMPANIES,
                PlatformApi.companyJson(CnpjFixture.random(), "Posto Reenvio", adminEmail)));
        var firstToken = InvitationTokens.awaitLinkToken(mail, adminEmail, 1);

        var resent = client.post(PlatformApi.COMPANIES + "/" + id + "/admin-invitation/resend", "");

        assertThat(resent.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(resent, "$.email")).isEqualTo(adminEmail);
        assertThat(InvitationTokens.awaitLinkToken(mail, adminEmail, 2)).isNotEqualTo(firstToken);
    }

    @Test
    void shouldRejectResendWhenFirstAdminInvitationIsNotPending() throws Exception {
        var id = PlatformApi.createdId(PlatformApi.create(client, "Posto Revogado"));
        TenantContext.runAsSystem(() -> jdbcClient.sql("UPDATE invitations SET status = 'REVOKED' WHERE company_id = ?")
                .param(id).update());

        var resent = client.post(PlatformApi.COMPANIES + "/" + id + "/admin-invitation/resend", "");

        assertThat(resent.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(resent, "$.type")).endsWith("invitation-not-pending");
    }
}
