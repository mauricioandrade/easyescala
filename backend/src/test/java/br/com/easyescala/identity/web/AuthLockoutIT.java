package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AuthLockoutIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Test
    void shouldLockAccountForFifteenMinutesAfterFiveWrongPasswords() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        for (var attempt = 0; attempt < 5; attempt++) {
            assertThat(client.login(email, "senha-errada-123").getResponse().getStatus()).isEqualTo(401);
        }

        var whileLocked = client.login(email, IdentityFixture.PASSWORD);
        clock.advance(Duration.ofMinutes(14));
        var almostUnlocked = client.login(email, IdentityFixture.PASSWORD);
        clock.advance(Duration.ofMinutes(1).plusSeconds(1));
        var unlocked = client.login(email, IdentityFixture.PASSWORD);

        assertThat(whileLocked.getResponse().getStatus()).isEqualTo(401);
        assertThat(almostUnlocked.getResponse().getStatus()).isEqualTo(401);
        assertThat(unlocked.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldAnswerLockedAccountLikeUnknownEmail() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        for (var attempt = 0; attempt < 5; attempt++) {
            client.login(email, "senha-errada-123");
        }

        var locked = client.login(email, IdentityFixture.PASSWORD);
        var unknown = client.login(IdentityFixture.uniqueEmail(), IdentityFixture.PASSWORD);

        assertThat(locked.getResponse().getContentAsString()).isEqualTo(unknown.getResponse().getContentAsString());
    }

    @Test
    void shouldResetFailureCountAfterSuccessfulLogin() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var client = newClient();
        for (var attempt = 0; attempt < 4; attempt++) {
            client.login(email, "senha-errada-123");
        }
        client.login(email, IdentityFixture.PASSWORD);
        for (var attempt = 0; attempt < 4; attempt++) {
            client.login(email, "senha-errada-123");
        }

        var afterNewFailures = client.login(email, IdentityFixture.PASSWORD);

        assertThat(afterNewFailures.getResponse().getStatus()).isEqualTo(200);
    }
}
