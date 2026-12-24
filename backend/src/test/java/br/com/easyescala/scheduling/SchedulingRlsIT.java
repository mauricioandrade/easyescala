package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.ShiftApi;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class SchedulingRlsIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldHideShiftsOfAnotherCompanyAtDatabaseLevel() throws Exception {
        var adminB = identity.companyAdmin();
        ApiClient clientB = newClient();
        clientB.login(adminB.email(), IdentityFixture.PASSWORD);
        ShiftApi.create(clientB, ShiftApi.MORNING);
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), identity.companyAdmin().companyId()));

        var visible = jdbcClient.sql("SELECT count(*) FROM shifts WHERE company_id = ?")
                .param(adminB.companyId()).query(Long.class).single();

        assertThat(visible).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"schedule_settings", "shifts", "schedule_patterns", "schedule_pattern_positions",
        "coverage_requirements", "pattern_assignments", "pattern_assignment_overrides", "holiday_balance_openings",
        "monthly_schedules", "day_assignments", "work_segments", "known_warnings", "known_warning_employees"})
    void shouldForceRowLevelSecurityOnEverySchedulingTable(String table) {
        var forced = jdbcClient.sql("SELECT relrowsecurity AND relforcerowsecurity FROM pg_class WHERE relname = ?")
                .param(table).query(Boolean.class).single();

        assertThat(forced).isTrue();
    }
}
