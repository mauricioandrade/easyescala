package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class SessionTimeoutIT extends ApiIntegrationTest {

    private static final long EIGHT_HOURS_IN_SECONDS = Duration.ofHours(8).toSeconds();

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldExpireSessionAfterEightHoursWithoutUse() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var user = identity.activeMember(email);
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        var principal = user.getId().toString();

        var maxInactive = jdbcClient.sql("SELECT max_inactive_interval FROM spring_session WHERE principal_name = ?")
                .param(principal).query(Integer.class).single();
        var shift = Duration.ofHours(8).plusMinutes(1).toMillis();
        jdbcClient.sql("UPDATE spring_session SET last_access_time = last_access_time - ?, expiry_time = expiry_time - ? "
                + "WHERE principal_name = ?").params(shift, shift, principal).update();

        var response = client.get("/api/v1/auth/session");

        assertThat(maxInactive).isEqualTo(EIGHT_HOURS_IN_SECONDS);
        assertThat(response.getResponse().getStatus()).isEqualTo(401);
    }
}
