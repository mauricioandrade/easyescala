package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.LinkedEmployees;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import br.com.easyescala.workforce.service.EmploymentAccessJob;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmploymentAccessJobIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private EmploymentAccessJob job;

    private ApiClient admin;
    private UUID department;
    private LinkedEmployees linkedEmployees;

    @BeforeEach
    void setUp() throws Exception {
        var account = identity.companyAdmin();
        admin = newClient();
        admin.login(account.email(), IdentityFixture.PASSWORD);
        department = StructureApi.defaultDepartmentId(admin);
        linkedEmployees = new LinkedEmployees(identity, new WorkforceSql(jdbcClient), admin, account.companyId());
    }

    @Test
    void shouldEndEmployeeAccessOnTheDayAfterDismissalOnlyOnce() throws Exception {
        var linked = linkedEmployees.create(Role.EMPLOYEE, department);
        var session = login(linked.email());
        EmploymentApi.dismiss(admin, linked.employeeId(), LocalDate.now(), FIRST_ETAG);
        job.run();
        var sameDay = linkedEmployees.membershipStatus(linked);
        clock.advance(Duration.ofDays(1));

        job.run();
        job.run();

        assertThat(sameDay).isEqualTo("ACTIVE");
        assertThat(linkedEmployees.membershipStatus(linked)).isEqualTo("INACTIVE");
        assertThat(session.get("/api/v1/auth/session").getResponse().getStatus()).isEqualTo(401);
        var relogin = newClient().login(linked.email(), IdentityFixture.PASSWORD);
        assertThat(relogin.getResponse().getStatus()).isEqualTo(401);
        assertThat(Json.<String>read(relogin, "$.type")).endsWith("/access-ended");
        assertThat(revokedEvents(linked.employeeId())).isOne();
    }

    @Test
    void shouldKeepManagementAccessOfDismissedEmployee() throws Exception {
        var linked = linkedEmployees.create(Role.MANAGER, department);
        EmploymentApi.dismiss(admin, linked.employeeId(), LocalDate.now(), FIRST_ETAG);
        clock.advance(Duration.ofDays(1));

        job.run();

        assertThat(linkedEmployees.membershipStatus(linked)).isEqualTo("ACTIVE");
    }

    private ApiClient login(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }

    private long revokedEvents(UUID employeeId) {
        return TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT count(*) FROM audit_events WHERE target_id = ? AND type = 'employee-access.revoked'")
                .param(employeeId).query(Long.class).single());
    }
}
