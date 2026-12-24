package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.ShiftApi;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScheduleElsewhereIT extends ScheduleIntegrationTest {

    private static final String MARCH = "2027-03";
    private static final String NIGHT = """
            {"code":"N","name":"Noite","start":"22:00","end":"06:00","breakMinutes":60,"breakSlots":[]}
            """;
    private String night;

    @BeforeEach
    void createNightShift() throws Exception {
        night = Json.read(ShiftApi.create(admin, NIGHT), "$.id");
    }

    @Test
    void shouldRefuseNightThatRunsIntoTheNextMonth() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, LocalDate.parse("2027-03-01"), "M------");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var path = ScheduleApi.path(pista, FEBRUARY);
        var beforeMarch = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.work(ana, "2027-02-28", night));
        ScheduleApi.edit(admin, path, "\"1\"", ScheduleApi.off(ana, "2027-02-28", "REST"));
        ScheduleApi.generate(admin, pista, MARCH);

        var afterMarch = ScheduleApi.edit(admin, path, "\"2\"", ScheduleApi.work(ana, "2027-02-28", night));

        assertThat(beforeMarch.getResponse().getStatus()).isEqualTo(200);
        assertProblem(afterMarch, 422, "/blocking-violation");
    }

    @Test
    void shouldSeeTheDaysInTheOtherDepartmentOnceTransferred() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");
        var carla = employee("Carla", TODAY);
        assign(carla, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + carla));
        EmployeeApi.transfer(admin, carla, caixa, LocalDate.parse("2027-02-10"), etag);

        var inCaixa = ScheduleApi.generate(admin, caixa, FEBRUARY);
        var refused = ScheduleApi.edit(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"",
                ScheduleApi.work(carla, "2027-02-09", night));

        assertThat(ScheduleApi.<Map<String, Object>>violations(inCaixa, "CONSECUTIVE_WORK_DAYS", "facts"))
                .singleElement().satisfies(facts -> assertThat(facts).containsEntry("workDays", 28));
        assertThat(ScheduleApi.<String>cells(inCaixa, carla, "locked").subList(0, 9))
                .containsOnly("OTHER_DEPARTMENT");
        assertProblem(refused, 422, "/blocking-violation");
    }
}
