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
import org.springframework.test.web.servlet.MvcResult;

class ManagerAdminIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private ApiClient manager;
    private UUID pista;
    private UUID caixa;
    private String managerId;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
        var email = IdentityFixture.uniqueEmail();
        ManagerInvitations.invite(admin, email, Set.of(pista));
        manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);
        managerId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
    }

    @Test
    void shouldListManagersWithTheirDepartments() throws Exception {
        var page = admin.get("/api/v1/members?role=MANAGER");

        assertThat(Json.<List<String>>read(page, "$.content[0].departments[*].name")).containsExactly("Pista");
    }

    @Test
    void shouldApplyNewDepartmentsOnManagerNextRequest() throws Exception {
        var response = changeDepartments(managerId, caixa);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<List<String>>read(response, "$.departments[*].name")).containsExactly("Caixa");
        assertThat(Json.<List<String>>read(manager.get("/api/v1/departments"), "$[*].name")).containsExactly("Caixa");
    }

    @Test
    void shouldRejectEmptyDepartmentList() throws Exception {
        var response = admin.put("/api/v1/members/" + managerId + "/departments", "{\"departmentIds\":[]}");

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldTreatArchivedDepartmentAsMissing() throws Exception {
        admin.post("/api/v1/departments/" + caixa + "/archive", "");

        var response = changeDepartments(managerId, caixa);

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldRefuseDepartmentsForAdminMembership() throws Exception {
        var adminId = Json.<List<String>>read(admin.get("/api/v1/members?role=COMPANY_ADMIN"), "$.content[*].id")
                .getFirst();

        var response = changeDepartments(adminId, pista);

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/not-a-manager");
    }

    private MvcResult changeDepartments(String memberId, UUID department)
            throws Exception {
        return admin.put("/api/v1/members/" + memberId + "/departments",
                "{\"departmentIds\":[\"%s\"]}".formatted(department));
    }
}
