package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.ShiftApi;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class ScheduleEditInputIT extends ScheduleIntegrationTest {

    @Autowired
    private JdbcClient jdbcClient;
    private UUID ana;
    private String rest;

    @BeforeEach
    void generateDraft() throws Exception {
        ana = employee("Ana", TODAY);
        assign(ana, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        rest = ScheduleApi.off(ana, "2027-02-01", "REST");
    }

    @Test
    void shouldRefuseMissingOrStaleTag() throws Exception {
        ScheduleApi.edit(admin, path(), "\"0\"", rest);

        assertRefused(null, 428, rest);
        assertRefused("\"0\"", 412, rest);
    }

    @Test
    void shouldRefuseEmptyOrTooLargeBatch() throws Exception {
        assertRefused("\"0\"", 400);
        assertRefused("\"0\"", 400, Collections.nCopies(2001, rest).toArray(String[]::new));
    }

    @Test
    void shouldRefuseInconsistentChanges() throws Exception {
        assertRefused("\"0\"", 422, rest, rest);
        assertRefused("\"0\"", 422, ScheduleApi.off(ana, "2027-03-01", "REST"));
        assertRefused("\"0\"", 422, ScheduleApi.off(ana, "2027-02-01", "UNSET"));
        assertRefused("\"0\"", 422, ScheduleApi.off(ana, "2027-02-01", "WORK"));
        assertRefused("\"0\"", 422, ScheduleApi.workWithBreak(rest, "09:00"));
    }

    @Test
    void shouldRefuseUnknownEmployeeOrShift() throws Exception {
        assertRefused("\"0\"", 404, ScheduleApi.off(UUID.randomUUID(), "2027-02-01", "REST"));
        assertRefused("\"0\"", 404, ScheduleApi.work(ana, "2027-02-01", UUID.randomUUID().toString()));
    }

    @Test
    void shouldAcceptArchivedShiftOnlyWhereItAlreadyIs() throws Exception {
        admin.post(ShiftApi.BASE_PATH + "/" + morning + "/archive", "");
        admin.post(ShiftApi.BASE_PATH + "/" + afternoon + "/archive", "");

        var kept = ScheduleApi.edit(admin, path(), "\"0\"", ScheduleApi.work(ana, "2027-02-01", morning));

        assertThat(kept.getResponse().getStatus()).isEqualTo(200);
        assertRefused("\"1\"", 422, ScheduleApi.work(ana, "2027-02-01", afternoon));
    }

    @Test
    void shouldRefuseToEditPublishedSchedule() throws Exception {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("UPDATE monthly_schedules SET status = 'PUBLISHED', published_at = now(), published_by = ? "
                    + "WHERE department_id = ?").params(owner.userId(), pista).update();
        });

        var result = ScheduleApi.edit(admin, path(), "\"0\"", rest);

        assertThat(result.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(result, "$.type")).endsWith("/schedule-published");
    }

    private void assertRefused(String etag, int status, String... changes) throws Exception {
        var result = ScheduleApi.edit(admin, path(), etag, changes);
        assertThat(result.getResponse().getStatus()).isEqualTo(status);
    }

    private String path() {
        return ScheduleApi.path(pista, FEBRUARY);
    }
}
