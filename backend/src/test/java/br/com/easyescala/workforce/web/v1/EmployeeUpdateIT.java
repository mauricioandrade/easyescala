package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CpfFixture;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeUpdateIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;
    private NewEmployeeJson original;
    private UUID id;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
        original = NewEmployeeJson.valid(pista);
        id = EmployeeApi.createId(admin, original);
    }

    @Test
    void shouldUpdateDataAndReturnNewEtagWithRecalculatedWarning() throws Exception {
        var changed = original.withName("Ana Souza Lima").withWeeklyHours("44");

        var response = EmployeeApi.update(admin, id, changed, FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(response.getResponse().getHeader("ETag")).isNotEqualTo(FIRST_ETAG);
        assertThat(Json.<String>read(response, "$.name")).isEqualTo("Ana Souza Lima");
        assertThat(Json.<String>read(response, "$.warnings[0].code")).isEqualTo("CONTRACT_ABOVE_WEEKLY_LIMIT");
    }

    @Test
    void shouldRejectStaleEtag() throws Exception {
        EmployeeApi.update(admin, id, original.withName("Ana Souza Lima"), FIRST_ETAG);

        var response = EmployeeApi.update(admin, id, original.withName("Ana Lima"), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(412);
    }

    @Test
    void shouldRequireIfMatch() throws Exception {
        var response = EmployeeApi.update(admin, id, original.withName("Ana Lima"), null);

        assertThat(response.getResponse().getStatus()).isEqualTo(428);
    }

    @Test
    void shouldRejectCpfOfAnotherEmployee() throws Exception {
        var otherCpf = CpfFixture.random();
        EmployeeApi.create(admin, original.withCpf(otherCpf));

        var response = EmployeeApi.update(admin, id, original.withCpf(otherCpf), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/cpf-already-registered");
    }

    @Test
    void shouldRejectEmailOfAnotherActiveEmployee() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        EmployeeApi.create(admin, original.withCpf(CpfFixture.random()).withEmail(email));

        var response = EmployeeApi.update(admin, id, original.withEmail(email), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/email-in-use");
    }

    @Test
    void shouldHideEmployeeFromAdminOfAnotherCompany() throws Exception {
        var otherAdmin = newClient();
        otherAdmin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);

        var list = otherAdmin.get("/api/v1/employees");
        var update = EmployeeApi.update(otherAdmin, id, original.withName("Ana Lima"), FIRST_ETAG);

        assertThat(Json.<Integer>read(list, "$.totalElements")).isZero();
        assertThat(update.getResponse().getStatus()).isEqualTo(404);
    }
}
