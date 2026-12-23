package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmployeeInvitationApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeInvitationScopeIT extends ApiIntegrationTest {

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
    void shouldHideEmployeeOfOtherDepartmentOnInvitation() throws Exception {
        var employeeOfCaixa = EmployeeApi.createId(admin,
                NewEmployeeJson.valid(caixa).withEmail(IdentityFixture.uniqueEmail()));

        var invite = EmployeeInvitationApi.invite(managerOfPista, employeeOfCaixa);
        var revoke = EmployeeInvitationApi.revoke(managerOfPista, employeeOfCaixa);

        assertThat(invite.getResponse().getStatus()).isEqualTo(404);
        assertThat(revoke.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldLetManagerInviteEmployeeOfOwnDepartment() throws Exception {
        var employeeOfPista = EmployeeApi.createId(admin,
                NewEmployeeJson.valid(pista).withEmail(IdentityFixture.uniqueEmail()));

        var invite = EmployeeInvitationApi.invite(managerOfPista, employeeOfPista);

        assertThat(invite.getResponse().getStatus()).isEqualTo(200);
    }
}
