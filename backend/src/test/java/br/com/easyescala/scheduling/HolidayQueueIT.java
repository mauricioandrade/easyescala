package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.HolidayBalanceApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class HolidayQueueIT extends ScheduleIntegrationTest {

    private static final String FIRST = "2027-02-09";
    private static final String SECOND = "2027-02-16";
    private UUID ana;
    private UUID bruno;
    private UUID carla;

    @BeforeEach
    void generateDraftWithTwoHolidays() throws Exception {
        ana = employee("Ana", TODAY);
        bruno = employee("Bruno", TODAY);
        carla = employee("Carla", TODAY);
        HolidayApi.create(admin, establishment, FIRST);
        HolidayApi.create(admin, establishment, SECOND);
        ScheduleApi.generate(admin, pista, FEBRUARY);
    }

    @Test
    void shouldPutWhoWorkedFewerHolidaysFirstAndFillTheShifts() throws Exception {
        HolidayBalanceApi.open(admin, bruno, 0, 3);
        HolidayBalanceApi.open(admin, ana, 0, 1);
        coverOnHolidays(2);

        var queue = queue(admin, SECOND);

        assertThat(names(queue)).containsExactly("Carla", "Ana", "Bruno");
        assertThat(Json.<List<Integer>>read(queue, "$.order[*].workedInYear")).containsExactly(0, 1, 3);
        assertThat(Json.<List<String>>read(queue, "$.byShift[0].suggested"))
                .containsExactly(carla.toString(), ana.toString());
    }

    @Test
    void shouldPutWhoWorkedTheLastHolidayAfterTheOthers() throws Exception {
        HolidayBalanceApi.open(admin, bruno, 0, 1);
        HolidayBalanceApi.open(admin, carla, 0, 1);
        ScheduleApi.edit(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"", ScheduleApi.work(ana, FIRST, morning));

        var queue = queue(admin, SECOND);

        assertThat(names(queue)).containsExactly("Bruno", "Carla", "Ana");
        assertThat(Json.<List<Boolean>>read(queue, "$.order[*].workedLast")).containsExactly(false, false, true);
    }

    @Test
    void shouldNotCountTheHolidayItselfNorSuggestWhoIsAway() throws Exception {
        ScheduleApi.edit(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"", ScheduleApi.work(ana, FIRST, morning),
                ScheduleApi.off(bruno, FIRST, "VACATION"));

        var queue = queue(admin, FIRST);

        assertThat(names(queue)).containsExactly("Ana", "Carla");
        assertThat(Json.<List<Integer>>read(queue, "$.order[*].workedInYear")).containsExactly(0, 0);
    }

    @Test
    void shouldRefuseOrdinaryDayAndHideFromOtherDepartments() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");

        assertProblem(queue(admin, "2027-02-10"), 422, "/not-a-holiday");
        assertProblem(queue(managerOf(caixa), FIRST), 404, "/not-found");
    }

    private void coverOnHolidays(int people) throws Exception {
        var coverage = "/api/v1/coverage-requirements?departmentId=" + pista;
        var headers = new HttpHeaders();
        headers.setIfMatch(EmploymentApi.etag(admin.get(coverage)));
        admin.put(coverage, "[{\"shiftId\":\"%s\",\"weekday\":1,\"saturday\":1,\"sunday\":1,\"holiday\":%d}]"
                .formatted(morning, people), headers);
    }

    private MvcResult queue(ApiClient client, String date) throws Exception {
        return client.get(ScheduleApi.path(pista, FEBRUARY) + "/holiday-queue?date=" + date);
    }

    private static List<String> names(MvcResult queue) {
        return Json.read(queue, "$.order[*].name");
    }
}
