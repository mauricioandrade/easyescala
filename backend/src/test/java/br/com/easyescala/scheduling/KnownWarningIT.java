package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.KnownWarningApi;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

class KnownWarningIT extends ScheduleIntegrationTest {

    private UUID caixa;
    private UUID ana;
    private UUID carla;

    @BeforeEach
    void createEmployees() throws Exception {
        caixa = StructureApi.departmentId(admin, establishment, "Caixa");
        ana = employee("Ana", TODAY);
        carla = EmployeeApi.createId(admin, NewEmployeeJson.valid(caixa).withName("Carla").withAdmission(TODAY));
    }

    @Test
    void shouldListWarningWithTheEmployeesOfTheDepartmentUntilRevoked() throws Exception {
        var id = Json.<String>read(KnownWarningApi.create(admin, "INTER_SHIFT_REST", ana, carla), "$.id");

        var listed = KnownWarningApi.list(admin, pista);
        var revoked = KnownWarningApi.revoke(admin, id);
        var afterwards = KnownWarningApi.list(admin, pista);

        assertThat(Json.<List<String>>read(listed, "$[*].reason")).containsExactly(KnownWarningApi.REASON);
        assertThat(Json.<List<String>>read(listed, "$[0].employees[*].name")).containsExactly("Ana");
        assertThat(revoked.getResponse().getStatus()).isEqualTo(204);
        assertThat(Json.<List<Object>>read(afterwards, "$")).isEmpty();
        assertThat(KnownWarningApi.revoke(admin, id).getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldRefuseShortReasonAndRulesNotFromTheLaw() throws Exception {
        var blank = KnownWarningApi.createWithReason(admin, "              ", ana);
        var tooShort = KnownWarningApi.createWithReason(admin, "acordo", ana);
        var coverage = KnownWarningApi.create(admin, "COVERAGE", ana);
        var overlap = KnownWarningApi.create(admin, "SHIFT_OVERLAP", ana);

        assertStatuses(List.of(blank, tooShort, coverage, overlap), 400, 400, 422, 422);
        assertThat(Json.<String>read(coverage, "$.type")).endsWith("/not-a-legal-warning");
    }

    @Test
    void shouldLimitManagerToEmployeesOfTheirDepartments() throws Exception {
        var manager = managerOf(pista);
        var shared = Json.<String>read(KnownWarningApi.create(admin, "WEEKLY_HOURS", ana, carla), "$.id");

        var own = KnownWarningApi.create(manager, "INTER_SHIFT_REST", ana);

        assertStatuses(List.of(own, KnownWarningApi.create(manager, "INTER_SHIFT_REST", ana, carla),
                KnownWarningApi.list(manager, caixa), KnownWarningApi.revoke(manager, shared),
                KnownWarningApi.revoke(manager, Json.read(own, "$.id"))), 201, 404, 404, 404, 204);
    }

    @Test
    void shouldHideWarningsFromAnotherCompany() throws Exception {
        var id = Json.<String>read(KnownWarningApi.create(admin, "INTER_SHIFT_REST", ana), "$.id");
        ApiClient outsider = client(identity.companyAdmin().email());

        assertStatuses(List.of(KnownWarningApi.list(outsider, pista), KnownWarningApi.revoke(outsider, id),
                KnownWarningApi.create(outsider, "INTER_SHIFT_REST", ana)), 404, 404, 404);
    }

    @Test
    void shouldMarkTheWarningAsKnownInTheNextMonths() throws Exception {
        assign(ana, TODAY, "TM-----");
        KnownWarningApi.create(admin, "INTER_SHIFT_REST", ana);

        var march = ScheduleApi.generate(admin, pista, "2027-03");

        assertThat(ScheduleApi.<Boolean>violations(march, "INTER_SHIFT_REST", "known")).isNotEmpty()
                .containsOnly(true);
    }

    private static void assertStatuses(List<MvcResult> results, Integer... expected) {
        assertThat(results).extracting(result -> result.getResponse().getStatus()).containsExactly(expected);
    }
}
