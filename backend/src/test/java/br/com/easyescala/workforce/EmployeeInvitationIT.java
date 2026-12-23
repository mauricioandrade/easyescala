package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmployeeInvitationApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeInvitationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;
    @Autowired
    private JdbcClient jdbcClient;

    private IdentityFixture.CompanyAdmin adminAccount;
    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
    }

    @Test
    void shouldSeeOwnDataWhenEmployeeAcceptsInvitationWithNewAccount() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var employeeId = EmployeeInvitationApi.createInviting(admin, NewEmployeeJson.valid(pista).withEmail(email));
        var invitedAccess = EmployeeInvitationApi.appAccess(admin, employeeId);

        var employee = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);

        var mine = employee.get("/api/v1/me/employee");
        assertThat(invitedAccess).isEqualTo("INVITED");
        assertThat(mine.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(mine, "$.department.name")).isEqualTo("Pista");
        assertThat(EmployeeInvitationApi.appAccess(admin, employeeId)).isEqualTo("ACTIVE");
        assertThat(mail.lastTo(email).orElseThrow().body()).contains("consultar a sua escala");
    }

    @Test
    void shouldKeepManagerMembershipWhenManagerAcceptsEmployeeInvitation() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        var manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
        var employeeId = EmployeeInvitationApi.createInviting(admin, NewEmployeeJson.valid(pista).withEmail(email));
        var token = InvitationTokens.awaitLinkToken(mail, email, 2);

        var accepted = EmployeeInvitationApi.accept(manager, token);

        var userId = UUID.fromString(Json.read(manager.get("/api/v1/auth/session"), "$.user.id"));
        assertThat(accepted.getResponse().getStatus()).isEqualTo(200);
        assertThat(new WorkforceSql(jdbcClient).membershipRole(adminAccount.companyId(), userId)).isEqualTo("MANAGER");
        assertThat(manager.get("/api/v1/me/employee").getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<List<String>>read(manager.get("/api/v1/employees"), "$.content[*].id"))
                .contains(employeeId.toString());
    }

    @Test
    void shouldResendWithNewTokenWhenInvitingAgain() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var employeeId = EmployeeInvitationApi.createInviting(admin, NewEmployeeJson.valid(pista).withEmail(email));
        var firstToken = InvitationTokens.awaitLinkToken(mail, email, 1);

        var resent = EmployeeInvitationApi.invite(admin, employeeId);

        var secondToken = InvitationTokens.awaitLinkToken(mail, email, 2);
        assertThat(resent.getResponse().getStatus()).isEqualTo(200);
        assertThat(secondToken).isNotEqualTo(firstToken);
        assertThat(EmployeeInvitationApi.accept(newClient(), firstToken).getResponse().getStatus()).isEqualTo(404);
    }
}
