package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ChangePasswordIT extends ApiIntegrationTest {

    private static final String NEW_PASSWORD = "tucano-de-bico-verde";

    @Autowired
    private IdentityFixture identity;

    @Test
    void shouldEndOtherSessionsAndKeepCurrentWhenPasswordChanges() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var current = newClient();
        current.login(email, IdentityFixture.PASSWORD);
        var other = newClient();
        other.login(email, IdentityFixture.PASSWORD);

        var change = current.put("/api/v1/auth/password", body(IdentityFixture.PASSWORD, NEW_PASSWORD));

        assertThat(change.getResponse().getStatus()).isEqualTo(204);
        assertThat(other.get("/api/v1/auth/session").getResponse().getStatus()).isEqualTo(401);
        assertThat(current.get("/api/v1/auth/session").getResponse().getStatus()).isEqualTo(200);
        assertThat(newClient().login(email, NEW_PASSWORD).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRejectWeakNewPassword() throws Exception {
        var client = loggedInClient();

        var response = client.put("/api/v1/auth/password", body(IdentityFixture.PASSWORD, "password123"));

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(JsonPath.<String>read(response.getResponse().getContentAsString(), "$.type"))
                .endsWith("/weak-password");
    }

    @Test
    void shouldRejectWrongCurrentPassword() throws Exception {
        var client = loggedInClient();

        var response = client.put("/api/v1/auth/password", body("nao-e-a-senha-atual", NEW_PASSWORD));

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(JsonPath.<String>read(response.getResponse().getContentAsString(), "$.type"))
                .endsWith("/wrong-current-password");
    }

    private br.com.easyescala.support.ApiClient loggedInClient() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }

    private static String body(String current, String next) {
        return "{\"currentPassword\":\"%s\",\"newPassword\":\"%s\"}".formatted(current, next);
    }
}
