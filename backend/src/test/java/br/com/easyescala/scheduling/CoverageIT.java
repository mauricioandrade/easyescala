package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ShiftApi;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class CoverageIT extends ApiIntegrationTest {

    private static final String PATH = "/api/v1/coverage-requirements?departmentId=";

    @Autowired
    private IdentityFixture identity;
    private IdentityFixture.CompanyAdmin owner;
    private ApiClient admin;
    private UUID pista;
    private String morning;

    @BeforeEach
    void setUp() throws Exception {
        owner = identity.companyAdmin();
        admin = client(owner.email());
        pista = StructureApi.departmentId(admin, StructureApi.defaultEstablishmentId(admin), "Pista");
        morning = Json.read(ShiftApi.create(admin, ShiftApi.MORNING), "$.id");
    }

    @Test
    void shouldSaveCoverageWhenFingerprintIsCurrent() throws Exception {
        var empty = admin.get(PATH + pista);

        var saved = replace(admin, pista, empty.getResponse().getHeader("ETag"));
        var stale = replace(admin, pista, empty.getResponse().getHeader("ETag"));

        assertThat(Json.<List<Object>>read(empty, "$")).isEmpty();
        assertThat(saved.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<List<Integer>>read(admin.get(PATH + pista), "$[*].sunday")).containsExactly(2);
        assertThat(stale.getResponse().getStatus()).isEqualTo(412);
    }

    @Test
    void shouldRefuseArchivedShift() throws Exception {
        var etag = admin.get(PATH + pista).getResponse().getHeader("ETag");
        admin.post(ShiftApi.BASE_PATH + "/" + morning + "/archive", "");

        var result = replace(admin, pista, etag);

        assertThat(result.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(result, "$.type")).endsWith("/shift-archived");
    }

    @Test
    void shouldTreatDepartmentOfAnotherCompanyAsMissing() throws Exception {
        var other = client(identity.companyAdmin().email());
        var departmentOfOther = StructureApi.defaultDepartmentId(other);

        var result = admin.get(PATH + departmentOfOther);

        assertThat(result.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldLetManagerReadOnlyOwnDepartmentAndNeverWrite() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.MANAGER);
        var memberId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
        admin.put("/api/v1/members/" + memberId + "/departments", "{\"departmentIds\":[\"%s\"]}".formatted(pista));
        var manager = client(email);
        var etag = manager.get(PATH + pista).getResponse().getHeader("ETag");

        var own = manager.get(PATH + pista);
        var other = manager.get(PATH + StructureApi.defaultDepartmentId(admin));
        var write = replace(manager, pista, etag);

        assertThat(own.getResponse().getStatus()).isEqualTo(200);
        assertThat(other.getResponse().getStatus()).isEqualTo(404);
        assertThat(write.getResponse().getStatus()).isEqualTo(404);
    }

    private MvcResult replace(ApiClient client, UUID departmentId, String etag) throws Exception {
        var headers = new HttpHeaders();
        headers.setIfMatch(etag);
        var body = "[{\"shiftId\":\"%s\",\"weekday\":1,\"saturday\":1,\"sunday\":2,\"holiday\":2}]".formatted(morning);
        return client.put(PATH + departmentId, body, headers);
    }

    private ApiClient client(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }
}
