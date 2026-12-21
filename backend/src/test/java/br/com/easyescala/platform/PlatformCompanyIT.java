package br.com.easyescala.platform;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CapturingEmailSender;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.InvitationTokens;
import br.com.easyescala.support.Json;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class PlatformCompanyIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private CapturingEmailSender mail;

    private ApiClient client;

    @BeforeEach
    void setUp() throws Exception {
        client = PlatformApi.loginAsPlatformAdmin(identity, newClient());
    }

    @Test
    void shouldCreateCompanyInTrialWithDefaultUnitDepartmentAndPendingInvitation() throws Exception {
        var adminEmail = IdentityFixture.uniqueEmail();

        var created = client.post(PlatformApi.COMPANIES,
                PlatformApi.companyJson(CnpjFixture.random(), "Posto Novo", adminEmail));

        var id = PlatformApi.createdId(created);
        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(created.getResponse().getHeader("Location")).endsWith(PlatformApi.COMPANIES + "/" + id);
        assertThat(created.getResponse().getHeader("ETag")).isNotBlank();
        assertThat(Json.<String>read(created, "$.status")).isEqualTo("TRIAL");
        assertThat(Json.<String>read(created, "$.trialEndsOn")).isEqualTo(LocalDate.now(clock).plusDays(30).toString());
        assertThat(Json.<String>read(created, "$.firstAdminInvitation.status")).isEqualTo("PENDING");
        assertThat(count("SELECT count(*) FROM establishments WHERE company_id = ?", id)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM departments WHERE company_id = ?", id)).isEqualTo(1);
        assertThat(InvitationTokens.awaitLinkToken(mail, adminEmail, 1)).isNotBlank();
    }

    @Test
    void shouldRejectInvalidCnpjWithoutCreatingAnything() throws Exception {
        var adminEmail = IdentityFixture.uniqueEmail();
        var json = PlatformApi.companyJson("11111111111112", "Posto X", adminEmail);

        var result = client.post(PlatformApi.COMPANIES, json);

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        assertThat(count("SELECT count(*) FROM invitations WHERE email = ?", adminEmail)).isZero();
    }

    @Test
    void shouldRejectDuplicateCnpjWithoutCreatingAnything() throws Exception {
        var cnpj = CnpjFixture.random();
        var secondAdmin = IdentityFixture.uniqueEmail();
        client.post(PlatformApi.COMPANIES, PlatformApi.companyJson(cnpj, "Posto Um", IdentityFixture.uniqueEmail()));

        var result = client.post(PlatformApi.COMPANIES, PlatformApi.companyJson(cnpj, "Posto Dois", secondAdmin));

        assertThat(result.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(result, "$.type")).endsWith("cnpj-already-registered");
        assertThat(count("SELECT count(*) FROM companies WHERE cnpj = ?", cnpj)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM invitations WHERE email = ?", secondAdmin)).isZero();
    }

    @Test
    void shouldReturnNotFoundWhenCompanyDoesNotExist() throws Exception {
        var unknown = UUID.randomUUID();

        var detail = client.get(PlatformApi.COMPANIES + "/" + unknown);
        var resend = client.post(PlatformApi.COMPANIES + "/" + unknown + "/admin-invitation/resend", "");

        assertThat(detail.getResponse().getStatus()).isEqualTo(404);
        assertThat(resend.getResponse().getStatus()).isEqualTo(404);
    }

    private long count(String sql, Object param) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql(sql).param(param).query(Long.class).single());
    }
}
