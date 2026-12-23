package br.com.easyescala.identity.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ManagerInvitations;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ManagerInvitationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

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
    void shouldSeeOnlyAssignedDepartmentsWhenManagerAcceptsInvitation() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var invitation = ManagerInvitations.invite(admin, email, Set.of(pista));

        var manager = ManagerInvitations.acceptAsNewAccount(newClient(), mail, email);

        assertThat(invitation.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<List<String>>read(invitation, "$.departmentIds")).containsExactly(pista.toString());
        assertThat(Json.<List<String>>read(manager.get("/api/v1/departments"), "$[*].name")).containsExactly("Pista");
    }

    @Test
    void shouldGrantScopeWhenExistingAccountAcceptsManagerInvitation() throws Exception {
        var otherCompanyAdmin = identity.companyAdmin();
        ManagerInvitations.invite(admin, otherCompanyAdmin.email(), Set.of(pista));
        var token = InvitationTokens.awaitLinkToken(mail, otherCompanyAdmin.email(), 1);
        var manager = newClient();
        manager.login(otherCompanyAdmin.email(), IdentityFixture.PASSWORD);

        manager.post("/api/v1/public/invitations/" + token + "/accept", ManagerInvitations.ACCEPT_WITH_PASSWORD);

        assertThat(Json.<List<String>>read(manager.get("/api/v1/departments"), "$[*].name")).containsExactly("Pista");
    }

    @Test
    void shouldRejectManagerInvitationWithoutDepartments() throws Exception {
        var response = ManagerInvitations.invite(admin, IdentityFixture.uniqueEmail(), Set.of());

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/manager-without-departments");
    }

    @Test
    void shouldTreatDepartmentOfAnotherCompanyAsMissing() throws Exception {
        var otherAdmin = newClient();
        otherAdmin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var foreignDepartment = StructureApi.defaultDepartmentId(otherAdmin);

        var response = ManagerInvitations.invite(admin, IdentityFixture.uniqueEmail(), Set.of(foreignDepartment));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldRejectManagerInvitationForCurrentAdmin() throws Exception {
        var response = ManagerInvitations.invite(admin, adminAccount.email(), Set.of(pista));

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/already-member");
    }

    @Test
    void shouldFilterInvitationsByRole() throws Exception {
        ManagerInvitations.invite(admin, IdentityFixture.uniqueEmail(), Set.of(pista));

        var admins = admin.get("/api/v1/invitations?role=COMPANY_ADMIN");
        var managers = admin.get("/api/v1/invitations?role=MANAGER");

        assertThat(Json.<List<String>>read(admins, "$.content[*].role")).isEmpty();
        assertThat(Json.<List<String>>read(managers, "$.content[*].role")).containsExactly("MANAGER");
    }
}
