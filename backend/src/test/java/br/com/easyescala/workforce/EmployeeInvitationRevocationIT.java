package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmployeeInvitationApi;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeInvitationRevocationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private CapturingEmailSender mail;

    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        pista = StructureApi.defaultDepartmentId(admin);
    }

    @Test
    void shouldRevokePendingInvitation() throws Exception {
        var employeeId = EmployeeInvitationApi.createInviting(admin, withEmail());

        var revoked = EmployeeInvitationApi.revoke(admin, employeeId);
        var again = EmployeeInvitationApi.revoke(admin, employeeId);

        assertThat(revoked.getResponse().getStatus()).isEqualTo(204);
        assertThat(Json.<String>read(again, "$.type")).endsWith("/invitation-not-pending");
        assertThat(EmployeeInvitationApi.appAccess(admin, employeeId)).isEqualTo("NONE");
    }

    @Test
    void shouldInvalidateLinkWhenEmailChanges() throws Exception {
        var employee = withEmail();
        var employeeId = EmployeeInvitationApi.createInviting(admin, employee);
        var token = InvitationTokens.awaitLinkToken(mail, employee.email(), 1);
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + employeeId));

        EmployeeApi.update(admin, employeeId, employee.withEmail(IdentityFixture.uniqueEmail()), etag);

        var accepted = EmployeeInvitationApi.accept(newClient(), token);
        assertThat(Json.<String>read(accepted, "$.type")).endsWith("/invitation-invalid");
        assertThat(EmployeeInvitationApi.appAccess(admin, employeeId)).isEqualTo("NONE");
    }

    @Test
    void shouldInvalidateLinkWhenEmployeeIsDismissed() throws Exception {
        var employee = withEmail().withAdmission(LocalDate.now().minusYears(1));
        var employeeId = EmployeeInvitationApi.createInviting(admin, employee);
        var token = InvitationTokens.awaitLinkToken(mail, employee.email(), 1);

        EmploymentApi.dismiss(admin, employeeId, LocalDate.now().minusDays(1), "\"0\"");

        var accepted = EmployeeInvitationApi.accept(newClient(), token);
        assertThat(Json.<String>read(accepted, "$.type")).endsWith("/invitation-invalid");
    }

    private NewEmployeeJson withEmail() {
        return NewEmployeeJson.valid(pista).withEmail(IdentityFixture.uniqueEmail());
    }
}
