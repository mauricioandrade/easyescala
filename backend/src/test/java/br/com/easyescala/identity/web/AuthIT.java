package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.company.CompanyService;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IdentityFixture;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class AuthIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldOpenSessionWithActiveCompanyWhenCredentialsAreRight() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var company = CompanyFixture.create(companyService);
        var user = identity.member(email);
        identity.grant(company.id(), user.getId(), Role.COMPANY_ADMIN);
        var client = newClient();

        var login = client.login(email.toUpperCase(), IdentityFixture.PASSWORD);

        assertThat(login.getResponse().getStatus()).isEqualTo(200);
        assertThat(client.sessionCookieValue()).isNotBlank();
        assertThat(read(login, "$.user.email")).isEqualTo(email);
        assertThat(read(login, "$.activeCompanyId")).isEqualTo(company.id().toString());
        assertThat(read(login, "$.memberships[0].companyName")).isEqualTo("Posto Teste");
        assertThat(read(login, "$.memberships[0].role")).isEqualTo("COMPANY_ADMIN");
        assertThat(client.get("/api/v1/auth/session").getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldInvalidateSessionWhenLoggingOut() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.member(email);
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        var cookieBeforeLogout = client.sessionCookieValue();

        var logout = client.post("/api/v1/auth/logout", "");

        assertThat(logout.getResponse().getStatus()).isEqualTo(204);
        var reused = newClientWithCookie(cookieBeforeLogout);
        assertThat(reused.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void shouldReturnUnauthorizedProblemWhenThereIsNoSession() throws Exception {
        var response = newClient().get("/api/v1/auth/session");

        assertThat(response.getResponse().getStatus()).isEqualTo(401);
        assertThat(read(response, "$.type")).isEqualTo("https://easyescala.com.br/problems/unauthenticated");
    }

    @Test
    void shouldRejectMutatingRequestWithoutCsrfToken() throws Exception {
        var response = newClient().postWithoutCsrf("/api/v1/auth/login", "{\"email\":\"a@b.com\",\"password\":\"x\"}");

        assertThat(response.getResponse().getStatus()).isEqualTo(403);
    }

    @Test
    void shouldGiveSameAnswerForWrongPasswordAndUnknownEmail() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.member(email);

        var wrongPassword = newClient().login(email, "senha-errada-123");
        var unknownEmail = newClient().login(IdentityFixture.uniqueEmail(), "senha-errada-123");

        assertThat(wrongPassword.getResponse().getStatus()).isEqualTo(401);
        assertThat(wrongPassword.getResponse().getContentAsString()).isEqualTo(unknownEmail.getResponse().getContentAsString());
        assertThat(read(unknownEmail, "$.type")).isEqualTo("https://easyescala.com.br/problems/invalid-credentials");
    }

    @Test
    void shouldCountFailedAttemptWhenPasswordIsLongerThanSeventyTwoBytes() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.member(email);

        var response = newClient().login(email, "ção".repeat(20));

        assertThat(response.getResponse().getStatus()).isEqualTo(401);
        assertThat(read(response, "$.type")).isEqualTo("https://easyescala.com.br/problems/invalid-credentials");
        assertThat(jdbcClient.sql("SELECT failed_login_attempts FROM users WHERE email = ?").param(email)
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void shouldValidateLoginBody() throws Exception {
        var response = newClient().post("/api/v1/auth/login", "{\"email\":\"não-é-email\",\"password\":\"\"}");

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldAllowPlatformRoutesOnlyToPlatformAdmin() throws Exception {
        var adminEmail = IdentityFixture.uniqueEmail();
        identity.platformAdmin(adminEmail);
        var memberEmail = IdentityFixture.uniqueEmail();
        var company = CompanyFixture.create(companyService);
        identity.grant(company.id(), identity.member(memberEmail).getId(), Role.COMPANY_ADMIN);
        var admin = newClient();
        admin.login(adminEmail, IdentityFixture.PASSWORD);
        var member = newClient();
        member.login(memberEmail, IdentityFixture.PASSWORD);

        var asAdmin = admin.get("/api/v1/platform/companies-that-do-not-exist");
        var asMember = member.get("/api/v1/platform/companies-that-do-not-exist");

        assertThat(asAdmin.getResponse().getStatus()).isEqualTo(404);
        assertThat(asMember.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldEndSessionOnNextRequestWhenMembershipIsDeactivated() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var company = CompanyFixture.create(companyService);
        var user = identity.member(email);
        identity.grant(company.id(), user.getId(), Role.COMPANY_ADMIN);
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        deactivate(company.id(), user.getId());

        var afterDeactivation = client.get("/api/v1/auth/session");
        var nextRequest = client.get("/api/v1/auth/session");

        assertThat(afterDeactivation.getResponse().getStatus()).isEqualTo(401);
        assertThat(read(afterDeactivation, "$.type")).isEqualTo("https://easyescala.com.br/problems/session-ended");
        assertThat(nextRequest.getResponse().getStatus()).isEqualTo(401);
    }

    private MvcResult newClientWithCookie(String cookieValue) throws Exception {
        return mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/v1/auth/session").cookie(new jakarta.servlet.http.Cookie("SESSION", cookieValue))).andReturn();
    }

    private void deactivate(UUID companyId, UUID userId) {
        TenantContext.runAsSystem(() -> jdbcClient
                .sql("UPDATE memberships SET status = 'INACTIVE' WHERE company_id = ? AND user_id = ?")
                .params(companyId, userId).update());
    }

    private static String read(MvcResult result, String path) throws Exception {
        Object value = JsonPath.read(result.getResponse().getContentAsString(), path);
        return value == null ? null : value.toString();
    }
}
