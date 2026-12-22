package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import br.com.easyescala.support.WorkforceSql.Posting;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeListScopeIsolationIT extends ApiIntegrationTest {

    private static final String LIST = "/api/v1/employees";
    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;
    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldListOnlyOwnDepartmentAndPendingTransfersForManager() throws Exception {
        var company = company();
        EmployeeApi.create(company.admin(), NewEmployeeJson.valid(company.pista()).withName("Ana Souza"));
        EmployeeApi.create(company.admin(), NewEmployeeJson.valid(company.caixa()).withName("Bruno Lima"));
        var incoming = EmployeeApi.createId(company.admin(), NewEmployeeJson.valid(company.caixa()).withName("Carla"));
        transferLater(company, incoming);

        var response = company.managerOfPista().get(LIST);

        assertThat(Json.<List<String>>read(response, "$.content[*].name")).containsExactly("Ana Souza", "Carla");
    }

    @Test
    void shouldHideOtherDepartmentFromManagerOnUpdate() throws Exception {
        var company = company();
        var original = NewEmployeeJson.valid(company.caixa());
        var employeeOfCaixa = EmployeeApi.createId(company.admin(), original);

        var response = EmployeeApi.update(company.managerOfPista(), employeeOfCaixa, original, FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldLetDestinationManagerOnlyReadIncomingTransfer() throws Exception {
        var company = company();
        var original = NewEmployeeJson.valid(company.caixa());
        var incoming = EmployeeApi.createId(company.admin(), original);
        transferLater(company, incoming);

        var read = company.managerOfPista().get(LIST + "/" + incoming);
        var update = EmployeeApi.update(company.managerOfPista(), incoming, original, FIRST_ETAG);

        assertThat(Json.<Boolean>read(read, "$.readOnly")).isTrue();
        assertThat(update.getResponse().getStatus()).isEqualTo(404);
    }

    private void transferLater(Company company, UUID employeeId) {
        new WorkforceSql(jdbcClient).addPosting(company.id(), employeeId,
                new Posting(company.pista(), LocalDate.now().plusDays(3)));
    }

    private Company company() throws Exception {
        var account = identity.companyAdmin();
        var admin = newClient();
        admin.login(account.email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        var pista = StructureApi.departmentId(admin, centro, "Pista");
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        var manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
        var caixa = StructureApi.departmentId(admin, centro, "Caixa");
        return new Company(account.companyId(), admin, manager, pista, caixa);
    }

    private record Company(UUID id, ApiClient admin, ApiClient managerOfPista, UUID pista, UUID caixa) {
    }
}
