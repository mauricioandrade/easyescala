package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmployeeInvitationApi;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class EmployeeInvitationRulesIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        pista = StructureApi.defaultDepartmentId(admin);
    }

    @Test
    void shouldRejectInvitationWhenEmployeeHasNoEmail() throws Exception {
        var employeeId = EmployeeApi.createId(admin, pista);

        var response = EmployeeInvitationApi.invite(admin, employeeId);

        assertProblem(response, 422, "employee-without-email");
    }

    @Test
    void shouldRejectInvitationWhenEmployeeIsDismissed() throws Exception {
        var employee = withEmail().withAdmission(LocalDate.now().minusYears(1));
        var employeeId = EmployeeApi.createId(admin, employee);
        EmploymentApi.dismiss(admin, employeeId, LocalDate.now().minusDays(1), "\"0\"");

        var response = EmployeeInvitationApi.invite(admin, employeeId);

        assertProblem(response, 422, "employee-dismissed");
    }

    @Test
    void shouldRejectInvitationWhenEmployeeIsAlreadyLinked() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var employeeId = EmployeeApi.createId(admin, NewEmployeeJson.valid(pista).withEmail(email));
        new WorkforceSql(jdbcClient).linkUser(employeeId, identity.member(email).getId());

        var response = EmployeeInvitationApi.invite(admin, employeeId);

        assertProblem(response, 409, "already-linked");
    }

    @Test
    void shouldInviteEmployeeWithFutureAdmission() throws Exception {
        var employeeId = EmployeeApi.createId(admin, withEmail().withAdmission(LocalDate.now().plusDays(10)));

        var response = EmployeeInvitationApi.invite(admin, employeeId);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(response, "$.appAccess")).isEqualTo("INVITED");
    }

    private NewEmployeeJson withEmail() {
        return NewEmployeeJson.valid(pista).withEmail(IdentityFixture.uniqueEmail());
    }

    private static void assertProblem(MvcResult response, int status, String type) throws Exception {
        assertThat(response.getResponse().getStatus()).isEqualTo(status);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/" + type);
    }
}
