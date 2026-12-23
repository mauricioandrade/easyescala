package br.com.easyescala.identity.reset;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.time.Duration;
import java.util.regex.Pattern;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class PasswordResetIT extends ApiIntegrationTest {

    private static final Pattern RESET_LINK = Pattern.compile("http://localhost:5173/redefinir-senha/([A-Za-z0-9_-]+)");
    private static final String NEW_PASSWORD = "jabuticaba-no-quintal";

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private CapturingEmailSender mail;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldAnswerTheSameAndEmailOnlyExistingAccounts() throws Exception {
        var existing = IdentityFixture.uniqueEmail();
        identity.activeMember(existing);
        var unknown = IdentityFixture.uniqueEmail();
        var client = newClient();

        var forExisting = request(client, existing);
        var forUnknown = request(client, unknown);

        assertThat(forExisting.getResponse().getStatus()).isEqualTo(202);
        assertThat(forUnknown.getResponse().getStatus()).isEqualTo(202);
        assertThat(forExisting.getResponse().getContentAsString()).isEqualTo(forUnknown.getResponse().getContentAsString());
        assertThat(awaitToken(existing, 1)).isNotBlank();
        assertThat(mail.sentTo(unknown)).isEmpty();
    }

    @Test
    void shouldResetPasswordAndEndEveryOpenSession() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var otherBrowser = newClient();
        otherBrowser.login(email, IdentityFixture.PASSWORD);
        var client = newClient();
        request(client, email);
        var token = awaitToken(email, 1);

        var check = client.get("/api/v1/public/password-resets/" + token);
        var reset = client.post("/api/v1/public/password-resets/" + token, body(NEW_PASSWORD));

        assertThat(check.getResponse().getStatus()).isEqualTo(204);
        assertThat(reset.getResponse().getStatus()).isEqualTo(204);
        assertThat(otherBrowser.get("/api/v1/auth/session").getResponse().getStatus()).isEqualTo(401);
        assertThat(newClient().login(email, NEW_PASSWORD).getResponse().getStatus()).isEqualTo(200);
        assertThat(client.post("/api/v1/public/password-resets/" + token, body(NEW_PASSWORD)).getResponse().getStatus())
                .isEqualTo(404);
    }

    @Test
    void shouldRejectLinkOlderThanOneHour() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        request(client, email);
        var token = awaitToken(email, 1);

        clock.advance(Duration.ofMinutes(61));

        assertThat(client.get("/api/v1/public/password-resets/" + token).getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldInvalidatePreviousLinkWhenANewOneIsRequested() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        request(client, email);
        var first = awaitToken(email, 1);
        request(client, email);
        var second = awaitToken(email, 2);

        assertThat(client.get("/api/v1/public/password-resets/" + first).getResponse().getStatus()).isEqualTo(404);
        assertThat(client.get("/api/v1/public/password-resets/" + second).getResponse().getStatus()).isEqualTo(204);
    }

    @Test
    void shouldRejectWeakPasswordAndKeepLinkUsable() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        request(client, email);
        var token = awaitToken(email, 1);

        var weak = client.post("/api/v1/public/password-resets/" + token, body("password123"));

        assertThat(weak.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(weak, "$.type")).endsWith("/weak-password");
        assertThat(client.get("/api/v1/public/password-resets/" + token).getResponse().getStatus()).isEqualTo(204);
    }

    @Test
    void shouldNotEmailDisabledUser() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var user = identity.activeMember(email);
        jdbcClient.sql("UPDATE users SET status = 'DISABLED' WHERE id = ?").param(user.getId()).update();

        request(newClient(), email);

        Thread.sleep(300);
        assertThat(mail.sentTo(email)).isEmpty();
    }

    private static org.springframework.test.web.servlet.MvcResult request(ApiClient client, String email) throws Exception {
        return client.post("/api/v1/public/password-resets", "{\"email\":\"%s\"}".formatted(email));
    }

    private String awaitToken(String email, int expectedMessages) {
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> mail.sentTo(email).size() >= expectedMessages);
        var matcher = RESET_LINK.matcher(mail.lastTo(email).orElseThrow().body());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private static String body(String password) {
        return "{\"newPassword\":\"%s\"}".formatted(password);
    }
}
