package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ShiftApi;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

class PatternIT extends ApiIntegrationTest {

    private static final String PATH = "/api/v1/schedule-patterns";
    private static final String REST = null;

    @Autowired
    private IdentityFixture identity;
    private IdentityFixture.CompanyAdmin owner;
    private ApiClient admin;
    private String morning;

    @BeforeEach
    void setUp() throws Exception {
        owner = identity.companyAdmin();
        admin = client(owner.email());
        morning = Json.read(ShiftApi.create(admin, ShiftApi.MORNING), "$.id");
    }

    @Test
    void shouldCreatePatternWithShiftsAndRestDays() throws Exception {
        var created = admin.post(PATH, pattern("Frentistas", morning, morning, REST));

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<List<String>>read(created, "$.positions")).containsExactly(morning, morning, null);
        assertThat(Json.<List<String>>read(admin.get(PATH), "$[*].name")).containsExactly("Frentistas");
        assertThat(Json.<List<String>>read(admin.get(PATH + "/templates"), "$[*].key")).contains("12x36", "5x2");
    }

    @Test
    void shouldRefuseRepeatedNameAndArchivedShift() throws Exception {
        admin.post(PATH, pattern("Frentistas", morning, REST));
        admin.post(ShiftApi.BASE_PATH + "/" + morning + "/archive", "");

        var repeated = admin.post(PATH, pattern("frentistas", REST));
        var archivedShift = admin.post(PATH, pattern("Outro", morning, REST));

        assertThat(repeated.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(repeated, "$.type")).endsWith("/pattern-name-taken");
        assertThat(archivedShift.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(archivedShift, "$.type")).endsWith("/shift-archived");
    }

    @Test
    void shouldUpdatePatternWhenVersionIsCurrent() throws Exception {
        String id = Json.read(admin.post(PATH, pattern("Frentistas", morning, REST)), "$.id");
        var headers = new HttpHeaders();
        headers.setIfMatch("\"0\"");

        var updated = admin.put(PATH + "/" + id, pattern("Frentistas", morning, morning, REST), headers);
        var stale = admin.put(PATH + "/" + id, pattern("Frentistas", REST), headers);

        assertThat(Json.<List<String>>read(updated, "$.positions")).hasSize(3);
        assertThat(stale.getResponse().getStatus()).isEqualTo(412);
    }

    @Test
    void shouldLetManagerReadPatternsButHideWrites() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.MANAGER);
        var manager = client(email);

        var list = manager.get(PATH);
        var create = manager.post(PATH, pattern("Gestor", REST));

        assertThat(list.getResponse().getStatus()).isEqualTo(200);
        assertThat(create.getResponse().getStatus()).isEqualTo(404);
    }

    private static String pattern(String name, String... positions) {
        var cycle = Arrays.stream(positions).map(id -> id == null ? "null" : "\"" + id + "\"").toList();
        return "{\"name\":\"%s\",\"twelveByThirtySix\":false,\"positions\":[%s]}"
                .formatted(name, String.join(",", cycle));
    }

    private ApiClient client(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }
}
