package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

class ScheduleEditIT extends ScheduleIntegrationTest {

    private UUID ana;
    private String path;

    @BeforeEach
    void generateDraft() throws Exception {
        ana = employee("Ana", TODAY);
        assign(ana, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        path = ScheduleApi.path(pista, FEBRUARY);
    }

    @Test
    void shouldTurnThreeDaysIntoRestAndKeepTheOthers() throws Exception {
        var result = ScheduleApi.edit(admin, path, "\"0\"", off("2027-02-01", "REST"), off("2027-02-02", "REST"),
                off("2027-02-03", "REST"));

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getResponse().getHeader("ETag")).isEqualTo("\"1\"");
        assertThat(kinds(result).subList(0, 4)).containsExactly("REST", "REST", "REST", "WORK");
        assertThat(kinds(admin.get(path))).isEqualTo(kinds(result));
    }

    @Test
    void shouldRefuseWorkOnVacationUntilItBecomesRest() throws Exception {
        var work = ScheduleApi.work(ana, "2027-02-01", morning);
        ScheduleApi.edit(admin, path, "\"0\"", off("2027-02-01", "VACATION"));

        var refused = ScheduleApi.edit(admin, path, "\"1\"", work, off("2027-02-02", "REST"));
        var unchanged = admin.get(path);
        ScheduleApi.edit(admin, path, "\"1\"", off("2027-02-01", "REST"));
        var accepted = ScheduleApi.edit(admin, path, "\"2\"", work);

        assertProblem(refused, 422, "/blocking-violation");
        assertThat(Json.<List<String>>read(refused, "$.violations[*].code")).containsExactly("WORK_ON_ABSENCE");
        assertThat(kinds(unchanged).subList(0, 2)).containsExactly("VACATION", "WORK");
        assertThat(accepted.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRefuseLockedDayAfterDismissal() throws Exception {
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + ana));
        EmploymentApi.dismiss(admin, ana, LocalDate.parse("2027-02-20"), etag);

        var result = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.work(ana, "2027-02-22", morning));

        assertProblem(result, 422, "/day-locked");
    }

    @Test
    void shouldSaveChangeWithLegalWarning() throws Exception {
        var result = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.work(ana, "2027-02-01", afternoon));

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(ScheduleApi.<String>violations(result, "INTER_SHIFT_REST", "severity"))
                .containsExactly("LEGAL_WARNING");
    }

    @Test
    void shouldMoveOnlyTheBreakOfTheDay() throws Exception {
        var work = ScheduleApi.work(ana, "2027-02-01", morning);

        var moved = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.workWithBreak(work, "10:30"));
        var outside = ScheduleApi.edit(admin, path, "\"1\"", ScheduleApi.workWithBreak(work, "13:00"));

        assertThat(ScheduleApi.<String>cells(moved, ana, "breakStart").getFirst()).isEqualTo("10:30");
        assertThat(ScheduleApi.<String>cells(moved, ana, "start").getFirst()).isEqualTo("05:00");
        assertProblem(outside, 422, "/invalid-day-change");
    }

    private String off(String date, String kind) {
        return ScheduleApi.off(ana, date, kind);
    }

    private List<String> kinds(MvcResult grid) {
        return ScheduleApi.cells(grid, ana, "kind");
    }

    private static void assertProblem(MvcResult result, int status, String type) {
        assertThat(result.getResponse().getStatus()).isEqualTo(status);
        assertThat(Json.<String>read(result, "$.type")).endsWith(type);
    }
}
