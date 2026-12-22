package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeScopeIsolationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private IdentityFixture.CompanyAdmin adminAccount;
    private ApiClient admin;
    private ApiClient managerOfPista;
    private UUID pista;
    private UUID caixa;

    @BeforeEach
    void setUp() throws Exception {
        adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        managerOfPista = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
    }

    @Test
    void shouldLetManagerCreateAndReadInOwnDepartment() throws Exception {
        var created = EmployeeApi.create(managerOfPista, NewEmployeeJson.valid(pista));

        var detail = managerOfPista.get("/api/v1/employees/" + Json.<String>read(created, "$.id"));

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(detail.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldHideOtherDepartmentFromManagerOnCreate() throws Exception {
        var response = EmployeeApi.create(managerOfPista, NewEmployeeJson.valid(caixa));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideEmployeeOfOtherDepartmentFromManager() throws Exception {
        var employeeOfCaixa = EmployeeApi.createId(admin, caixa);

        var response = managerOfPista.get("/api/v1/employees/" + employeeOfCaixa);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideEmployeeFromAdminOfAnotherCompany() throws Exception {
        var employee = EmployeeApi.createId(admin, pista);
        var otherAdmin = newClient();
        otherAdmin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);

        var response = otherAdmin.get("/api/v1/employees/" + employee);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldForbidEmployeeRoleOnEmployeeRoutes() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(adminAccount.companyId(), identity.member(email).getId(), Role.EMPLOYEE);
        var employee = newClient();
        employee.login(email, IdentityFixture.PASSWORD);

        var read = employee.get("/api/v1/employees/" + EmployeeApi.createId(admin, pista));
        var create = EmployeeApi.create(employee, NewEmployeeJson.valid(pista));

        assertThat(read.getResponse().getStatus()).isEqualTo(403);
        assertThat(create.getResponse().getStatus()).isEqualTo(403);
    }
}
