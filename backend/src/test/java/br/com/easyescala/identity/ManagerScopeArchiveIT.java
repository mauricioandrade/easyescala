package br.com.easyescala.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ManagerScopeArchiveIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private UUID pista;
    private UUID caixa;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
    }

    @Test
    void shouldRemoveArchivedDepartmentFromManagerScopeOnNextRequest() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista, caixa));
        var manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);

        admin.post("/api/v1/departments/" + caixa + "/archive", "");

        assertThat(Json.<List<String>>read(manager.get("/api/v1/departments"), "$[*].name")).containsExactly("Pista");
    }

    @Test
    void shouldRemoveArchivedDepartmentFromPendingManagerInvitation() throws Exception {
        ManagerInvitations.invite(admin, IdentityFixture.uniqueEmail(), Set.of(pista, caixa));

        admin.post("/api/v1/departments/" + caixa + "/archive", "");

        var pending = admin.get("/api/v1/invitations?role=MANAGER&status=PENDING");
        assertThat(Json.<List<String>>read(pending, "$.content[0].departmentIds")).containsExactly(pista.toString());
    }
}
