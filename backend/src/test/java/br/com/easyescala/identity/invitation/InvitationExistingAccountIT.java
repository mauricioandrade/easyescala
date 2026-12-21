package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IdentityFixture.CompanyAdmin;
import br.com.easyescala.support.InvitationFixture;
import br.com.easyescala.support.Json;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class InvitationExistingAccountIT extends ApiIntegrationTest {

    private static final String ACCEPT_BODY =
            "{\"acceptTerms\":true,\"termsVersion\":\"2026-12\",\"privacyVersion\":\"2026-12\"}";

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private InvitationFixture invitations;

    private CompanyAdmin adminOfA;
    private CompanyAdmin adminOfB;

    @BeforeEach
    void setUp() {
        adminOfA = identity.companyAdmin();
        adminOfB = identity.companyAdmin();
    }

    @Test
    void shouldRequireLoginWhenEmailAlreadyHasAccount() throws Exception {
        var token = invitations.inviteAndReadToken(adminOfB.companyId(), adminOfA.email());

        var preview = newClient().get("/api/v1/public/invitations/" + token);
        var accept = newClient().post("/api/v1/public/invitations/" + token + "/accept", ACCEPT_BODY);

        assertThat(Json.<Boolean>read(preview, "$.existingAccount")).isTrue();
        assertThat(accept.getResponse().getStatus()).isEqualTo(401);
        assertThat(Json.<String>read(accept, "$.type")).endsWith("/login-required");
    }

    @Test
    void shouldAddAccessToNewCompanyAndKeepTheOldOne() throws Exception {
        var token = invitations.inviteAndReadToken(adminOfB.companyId(), adminOfA.email());
        var client = newClient();
        client.login(adminOfA.email(), IdentityFixture.PASSWORD);

        var accept = client.post("/api/v1/public/invitations/" + token + "/accept", ACCEPT_BODY);

        assertThat(accept.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(accept, "$.activeCompanyId")).isEqualTo(adminOfB.companyId().toString());
        assertThat(Json.<List<String>>read(accept, "$.memberships[*].companyId"))
                .containsExactlyInAnyOrder(adminOfA.companyId().toString(), adminOfB.companyId().toString());
        assertThat(newClient().login(adminOfA.email(), IdentityFixture.PASSWORD).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRefuseWhenLoggedInWithAnotherEmail() throws Exception {
        var token = invitations.inviteAndReadToken(adminOfB.companyId(), adminOfA.email());
        var someoneElse = identity.companyAdmin();
        var client = newClient();
        client.login(someoneElse.email(), IdentityFixture.PASSWORD);

        var accept = client.post("/api/v1/public/invitations/" + token + "/accept", ACCEPT_BODY);

        assertThat(accept.getResponse().getStatus()).isEqualTo(401);
    }
}
