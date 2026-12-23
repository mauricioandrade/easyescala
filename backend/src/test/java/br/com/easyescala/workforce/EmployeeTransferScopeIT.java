package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeTransferScopeIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private UUID pista;
    private UUID caixa;
    private UUID loja;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
        loja = StructureApi.departmentId(admin, centro, "Loja");
    }

    @Test
    void shouldHideDestinationOutsideManagerScope() throws Exception {
        var manager = manager(Set.of(pista, caixa));
        var id = EmployeeApi.createId(manager, pista);

        var response = EmployeeApi.transfer(manager, id, loja, LocalDate.now().plusDays(1), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldLetDestinationManagerOnlyReadIncomingEmployee() throws Exception {
        var id = EmployeeApi.createId(admin, pista);
        var transfer = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(2), FIRST_ETAG);
        var etag = transfer.getResponse().getHeader("ETag");
        var managerOfCaixa = manager(Set.of(caixa));

        var read = managerOfCaixa.get("/api/v1/employees/" + id);
        var retransfer = EmployeeApi.transfer(managerOfCaixa, id, caixa, LocalDate.now().plusDays(3), etag);
        var cancel = EmployeeApi.cancelTransfer(managerOfCaixa, id, etag);

        assertThat(Json.<Boolean>read(read, "$.readOnly")).isTrue();
        assertThat(retransfer.getResponse().getStatus()).isEqualTo(404);
        assertThat(cancel.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideEmployeeFromUnrelatedManager() throws Exception {
        var id = EmployeeApi.createId(admin, pista);
        var managerOfLoja = manager(Set.of(loja));

        var response = EmployeeApi.transfer(managerOfLoja, id, loja, LocalDate.now().plusDays(1), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    private ApiClient manager(Set<UUID> departments) throws Exception {
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, departments);
        return ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
    }
}
