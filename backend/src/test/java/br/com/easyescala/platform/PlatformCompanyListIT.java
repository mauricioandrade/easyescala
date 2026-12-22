package br.com.easyescala.platform;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.WorkforceSql;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class PlatformCompanyListIT extends ApiIntegrationTest {

    private static final String STATUS_CHANGE = "{\"status\":\"%s\",\"note\":\"Ajuste comercial\"}";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private ApiClient client;

    @BeforeEach
    void setUp() throws Exception {
        client = PlatformApi.loginAsPlatformAdmin(identity, newClient());
    }

    @Test
    void shouldListOnlyTrialCompaniesWhenFilteringByStatus() throws Exception {
        var token = uniqueToken();
        PlatformApi.create(client, "Rede " + token + " A");
        changeStatus(PlatformApi.createdId(PlatformApi.create(client, "Rede " + token + " B")), "ACTIVE");
        changeStatus(PlatformApi.createdId(PlatformApi.create(client, "Rede " + token + " C")), "SUSPENDED");

        var page = client.get(PlatformApi.COMPANIES + "?status=TRIAL&q=" + token);

        assertThat(page.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<List<String>>read(page, "$.content[*].legalName")).containsExactly("Rede " + token + " A");
        assertThat(Json.<Integer>read(page, "$.content[0].activeEmployees")).isZero();
        assertThat(Json.<String>read(page, "$.content[0].firstAdminInvitationStatus")).isEqualTo("PENDING");
        assertThat(Json.<String>read(page, "$.content[0].trialEndsOn")).isNotBlank();
    }

    @Test
    void shouldFindCompanyByTradeNameOrCnpj() throws Exception {
        var token = uniqueToken();
        var cnpj = CnpjFixture.random();
        var json = PlatformApi.companyJson(cnpj, "Posto " + token, IdentityFixture.uniqueEmail());
        client.post(PlatformApi.COMPANIES, json);

        var byTradeName = client.get(PlatformApi.COMPANIES + "?q=" + token.toUpperCase() + " fantasia");
        var byCnpj = client.get(PlatformApi.COMPANIES + "?q=" + cnpj.substring(0, 2) + "." + cnpj.substring(2, 10));

        assertThat(Json.<List<String>>read(byTradeName, "$.content[*].cnpj")).containsExactly(cnpj);
        assertThat(Json.<List<String>>read(byCnpj, "$.content[*].cnpj")).contains(cnpj);
    }

    @Test
    void shouldShowRealCountOfActiveEmployees() throws Exception {
        var token = uniqueToken();
        var companyId = PlatformApi.createdId(PlatformApi.create(client, "Rede " + token));
        var workforce = new WorkforceSql(jdbcClient);
        workforce.insertEmployees(companyId, workforce.anyDepartmentOf(companyId), 9);
        workforce.dismissSome(companyId, 2);

        var page = client.get(PlatformApi.COMPANIES + "?q=" + token);

        assertThat(Json.<Integer>read(page, "$.content[0].activeEmployees")).isEqualTo(7);
    }

    private void changeStatus(UUID companyId, String status) throws Exception {
        var etag = PlatformApi.etag(client, companyId);
        PlatformApi.patchSubscription(client, companyId, etag, STATUS_CHANGE.formatted(status));
    }

    private static String uniqueToken() {
        return "t" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
