package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class InvitationIsolationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Test
    void shouldTreatInvitationOfAnotherCompanyAsMissing() throws Exception {
        var adminA = identity.companyAdmin();
        var adminB = identity.companyAdmin();
        var clientB = newClient();
        clientB.login(adminB.email(), IdentityFixture.PASSWORD);
        var invitationOfB = Json.<String>read(clientB.post("/api/v1/invitations",
                "{\"name\":\"Joana\",\"email\":\"%s\",\"role\":\"COMPANY_ADMIN\"}"
                        .formatted(IdentityFixture.uniqueEmail())), "$.id");
        var clientA = newClient();
        clientA.login(adminA.email(), IdentityFixture.PASSWORD);

        var list = clientA.get("/api/v1/invitations");
        var resend = clientA.post("/api/v1/invitations/" + invitationOfB + "/resend", "");
        var revoke = clientA.delete("/api/v1/invitations/" + invitationOfB);

        assertThat(Json.<List<String>>read(list, "$.content[*].id")).doesNotContain(invitationOfB);
        assertThat(resend.getResponse().getStatus()).isEqualTo(404);
        assertThat(revoke.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideInvitationRoutesWithoutCompanyAdminRole() throws Exception {
        var platformAdminEmail = IdentityFixture.uniqueEmail();
        identity.platformAdmin(platformAdminEmail);
        var client = newClient();
        client.login(platformAdminEmail, IdentityFixture.PASSWORD);

        var response = client.get("/api/v1/invitations");

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }
}
