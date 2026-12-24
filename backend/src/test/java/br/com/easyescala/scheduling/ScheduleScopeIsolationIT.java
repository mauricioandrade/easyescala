package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScheduleScopeIsolationIT extends ScheduleIntegrationTest {

    private static final String REST_ON_FIRST = ScheduleApi.off(null, "2027-02-01", "REST").replace("null", "%s");
    private UUID ana;

    @BeforeEach
    void generateDraft() throws Exception {
        ana = employee("Ana", TODAY);
        ScheduleApi.generate(admin, pista, FEBRUARY);
    }

    @Test
    void shouldLetManagerWorkOnlyOnTheirDepartments() throws Exception {
        var manager = managerOf(pista);

        var read = ScheduleApi.get(manager, pista, FEBRUARY);
        var generated = ScheduleApi.generate(manager, pista, "2027-03");
        var regenerated = ScheduleApi.regenerate(manager, ScheduleApi.path(pista, FEBRUARY), "\"0\"", ana);
        var edited = ScheduleApi.edit(manager, ScheduleApi.path(pista, FEBRUARY), "\"1\"",
                REST_ON_FIRST.formatted(ana));

        assertThat(List.of(read, generated, regenerated, edited))
                .extracting(result -> result.getResponse().getStatus()).containsExactly(200, 201, 200, 200);
    }

    @Test
    void shouldHideScheduleFromManagerOfAnotherDepartment() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");

        assertHiddenFrom(managerOf(caixa));
    }

    @Test
    void shouldHideScheduleFromAnotherCompany() throws Exception {
        assertHiddenFrom(client(identity.companyAdmin().email()));
    }

    @Test
    void shouldHideScheduleFromEmployee() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.EMPLOYEE);

        assertHiddenFrom(client(email));
    }

    private void assertHiddenFrom(ApiClient outsider) throws Exception {
        var read = ScheduleApi.get(outsider, pista, FEBRUARY);
        var generated = ScheduleApi.generate(outsider, pista, "2027-03");
        var regenerated = ScheduleApi.regenerate(outsider, ScheduleApi.path(pista, FEBRUARY), "\"0\"", ana);
        var edited = ScheduleApi.edit(outsider, ScheduleApi.path(pista, FEBRUARY), "\"0\"",
                REST_ON_FIRST.formatted(ana));
        assertThat(List.of(read, generated, regenerated, edited)).allSatisfy(result -> {
            assertThat(result.getResponse().getStatus()).isEqualTo(404);
            assertThat(Json.<String>read(result, "$.type")).endsWith("/not-found");
        });
    }

    private ApiClient managerOf(UUID departmentId) throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.MANAGER);
        var memberId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
        admin.put("/api/v1/members/" + memberId + "/departments",
                "{\"departmentIds\":[\"%s\"]}".formatted(departmentId));
        return client(email);
    }
}
