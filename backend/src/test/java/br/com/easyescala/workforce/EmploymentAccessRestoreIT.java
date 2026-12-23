package br.com.easyescala.workforce;

import static br.com.easyescala.support.EmploymentApi.etag;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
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

class EmploymentAccessRestoreIT extends ApiIntegrationTest {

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
    void shouldRestoreAccessRightAwayWhenReadmittedToday() throws Exception {
        var linked = linkedEmployees.create(Role.EMPLOYEE, department);
        var dismissed = EmploymentApi.dismiss(admin, linked.employeeId(), LocalDate.now().minusDays(1), FIRST_ETAG);
        var revokedRightAway = linkedEmployees.membershipStatus(linked);

        EmploymentApi.readmit(admin, linked.employeeId(), LocalDate.now(), department, etag(dismissed));

        assertThat(revokedRightAway).isEqualTo("INACTIVE");
        assertThat(linkedEmployees.membershipStatus(linked)).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRestoreAccessOnFutureReadmissionDate() throws Exception {
        var linked = linkedEmployees.create(Role.EMPLOYEE, department);
        var dismissed = EmploymentApi.dismiss(admin, linked.employeeId(), LocalDate.now().minusDays(1), FIRST_ETAG);
        EmploymentApi.readmit(admin, linked.employeeId(), LocalDate.now().plusDays(1), department, etag(dismissed));
        job.run();
        var beforeAdmission = linkedEmployees.membershipStatus(linked);
        clock.advance(Duration.ofDays(1));

        job.run();

        assertThat(beforeAdmission).isEqualTo("INACTIVE");
        assertThat(linkedEmployees.membershipStatus(linked)).isEqualTo("ACTIVE");
    }
}
