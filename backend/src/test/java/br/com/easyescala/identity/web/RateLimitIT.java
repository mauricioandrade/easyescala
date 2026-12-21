package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import org.junit.jupiter.api.Test;

class RateLimitIT extends ApiIntegrationTest {

    @Test
    void shouldRejectEleventhLoginInTheSameMinuteFromTheSameAddress() throws Exception {
        var client = newClient();
        for (var attempt = 0; attempt < 10; attempt++) {
            assertThat(client.login(IdentityFixture.uniqueEmail(), "qualquer-coisa").getResponse().getStatus()).isEqualTo(401);
        }

        var eleventh = client.login(IdentityFixture.uniqueEmail(), "qualquer-coisa");
        var otherAddress = newClient().login(IdentityFixture.uniqueEmail(), "qualquer-coisa");

        assertThat(eleventh.getResponse().getStatus()).isEqualTo(429);
        assertThat(eleventh.getResponse().getHeader("Retry-After")).isNotBlank();
        assertThat(eleventh.getResponse().getContentAsString()).contains("too-many-requests");
        assertThat(otherAddress.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void shouldRejectTwentyFirstPublicRequestInTheSameMinute() throws Exception {
        var client = newClient();
        for (var attempt = 0; attempt < 20; attempt++) {
            assertThat(client.get("/api/v1/public/does-not-exist").getResponse().getStatus()).isNotEqualTo(429);
        }

        var twentyFirst = client.get("/api/v1/public/does-not-exist");

        assertThat(twentyFirst.getResponse().getStatus()).isEqualTo(429);
    }
}
