package br.com.easyescala.workforce;

import static br.com.easyescala.support.EmploymentApi.etag;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmploymentScopeIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private ApiClient managerOfPista;
    private UUID pista;
    private UUID caixa;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        managerOfPista = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
    }

    @Test
    void shouldHideEmployeeOfOtherDepartmentOnDismissal() throws Exception {
        var employeeOfCaixa = EmployeeApi.createId(admin, caixa);

        var dismiss = EmploymentApi.dismiss(managerOfPista, employeeOfCaixa, LocalDate.now(), "\"0\"");
        var cancel = EmploymentApi.cancelDismissal(managerOfPista, employeeOfCaixa, "\"0\"");

        assertThat(dismiss.getResponse().getStatus()).isEqualTo(404);
        assertThat(cancel.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideEmployeeOfOtherDepartmentOnReadmission() throws Exception {
        var lastYear = LocalDate.now().minusYears(1);
        var employeeOfCaixa = EmployeeApi.createId(admin, NewEmployeeJson.valid(caixa).withAdmission(lastYear));
        var dismissed = EmploymentApi.dismiss(admin, employeeOfCaixa, LocalDate.now().minusDays(1), "\"0\"");

        var response = EmploymentApi.readmit(managerOfPista, employeeOfCaixa, LocalDate.now(), pista, etag(dismissed));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }
}
