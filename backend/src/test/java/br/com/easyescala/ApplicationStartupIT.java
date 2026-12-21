package br.com.easyescala;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.jdbc.core.JdbcTemplate;

class ApplicationStartupIT extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private HealthEndpoint healthEndpoint;

    @Test
    void shouldExposeTenantHelpersWhenFirstMigrationIsApplied() {
        var helpers = jdbcTemplate.queryForMap("SELECT current_company_id() AS company, rls_bypassed() AS bypass");

        assertThat(helpers).containsEntry("company", null).containsEntry("bypass", false);
    }

    @Test
    void shouldConnectAsApplicationRoleWithoutRlsBypass() {
        var bypassesRls = jdbcTemplate.queryForObject(
                "SELECT rolbypassrls OR rolsuper FROM pg_roles WHERE rolname = current_user", Boolean.class);

        assertThat(bypassesRls).isFalse();
    }

    @Test
    void shouldReportHealthUpWhenDatabaseIsReachable() {
        var health = healthEndpoint.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
    }
}
