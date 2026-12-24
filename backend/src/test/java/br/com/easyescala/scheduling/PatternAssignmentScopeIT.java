package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.PatternApi;
import br.com.easyescala.support.PatternApi.Assignment;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class PatternAssignmentScopeIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    private IdentityFixture.CompanyAdmin owner;
    private ApiClient admin;
    private UUID pista;
    private UUID employeeInPista;
    private UUID employeeInCaixa;
    private Assignment assignment;

    @BeforeEach
    void setUp() throws Exception {
        owner = identity.companyAdmin();
        admin = client(owner.email());
        var principal = StructureApi.defaultEstablishmentId(admin);
        pista = StructureApi.departmentId(admin, principal, "Pista");
        employeeInPista = EmployeeApi.createId(admin, pista);
        employeeInCaixa = EmployeeApi.createId(admin, StructureApi.departmentId(admin, principal, "Caixa"));
        assignment = Assignment.from(PatternApi.createId(admin, "Folga", (String) null), LocalDate.now(clock));
    }

    @Test
    void shouldLetManagerAssignOnlyInTheirDepartments() throws Exception {
        var manager = managerOfPista();

        var own = PatternApi.assign(manager, employeeInPista, assignment);
        var other = PatternApi.assign(manager, employeeInCaixa, assignment);
        var otherHistory = manager.get(PatternApi.assignmentsPath(employeeInCaixa));

        assertThat(own.getResponse().getStatus()).isEqualTo(201);
        assertThat(other.getResponse().getStatus()).isEqualTo(404);
        assertThat(otherHistory.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideEmployeesAndPatternsOfAnotherCompany() throws Exception {
        var outsider = client(identity.companyAdmin().email());
        var ownEmployee = EmployeeApi.createId(outsider, StructureApi.defaultDepartmentId(outsider));

        var foreignEmployee = PatternApi.assign(outsider, employeeInPista, assignment);
        var foreignPattern = PatternApi.assign(outsider, ownEmployee, assignment);
        var foreignHistory = outsider.get(PatternApi.assignmentsPath(employeeInPista));

        assertThat(foreignEmployee.getResponse().getStatus()).isEqualTo(404);
        assertThat(foreignPattern.getResponse().getStatus()).isEqualTo(404);
        assertThat(foreignHistory.getResponse().getStatus()).isEqualTo(404);
    }

    private ApiClient managerOfPista() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.MANAGER);
        var memberId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
        admin.put("/api/v1/members/" + memberId + "/departments", "{\"departmentIds\":[\"%s\"]}".formatted(pista));
        return client(email);
    }

    private ApiClient client(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }
}
