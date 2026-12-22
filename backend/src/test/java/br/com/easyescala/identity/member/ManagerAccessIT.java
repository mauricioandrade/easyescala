package br.com.easyescala.identity.member;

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

class ManagerAccessIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private ApiClient manager;
    private UUID pista;
    private String managerId;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
        managerId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
    }

    @Test
    void shouldEndManagerSessionWhenDeactivated() throws Exception {
        admin.patch("/api/v1/members/" + managerId, "{\"status\":\"INACTIVE\"}");

        var next = manager.get("/api/v1/departments");

        assertThat(next.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void shouldHideAdministrationRoutesFromManager() throws Exception {
        var members = manager.get("/api/v1/members");
        var invite = manager.post("/api/v1/invitations",
                "{\"name\":\"X\",\"email\":\"%s\",\"role\":\"COMPANY_ADMIN\"}"
                        .formatted(IdentityFixture.uniqueEmail()));

        assertThat(members.getResponse().getStatus()).isEqualTo(404);
        assertThat(invite.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldTreatManagerOfAnotherCompanyAsMissing() throws Exception {
        var otherAdmin = newClient();
        otherAdmin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);

        var response = otherAdmin.put("/api/v1/members/" + managerId + "/departments",
                "{\"departmentIds\":[\"%s\"]}".formatted(StructureApi.defaultDepartmentId(otherAdmin)));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }
}
