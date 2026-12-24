package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ScheduleApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class ScheduleRegenerationIT extends ScheduleIntegrationTest {

    @Autowired
    private JdbcClient jdbcClient;
    private UUID ana;
    private UUID bruno;
    private String path;

    @BeforeEach
    void generateDraft() throws Exception {
        ana = employee("Ana", TODAY);
        bruno = employee("Bruno", TODAY);
        assign(ana, TODAY, "M");
        assign(bruno, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        path = ScheduleApi.path(pista, FEBRUARY);
    }

    @Test
    void shouldKeepDraftWhenPatternChanges() throws Exception {
        assign(ana, TODAY, "T");

        var grid = admin.get(path);

        assertThat(ScheduleApi.<String>cells(grid, ana, "shiftId")).containsOnly(morning);
    }

    @Test
    void shouldReplaceOnlyChosenEmployees() throws Exception {
        editFirstDay(ana);
        editFirstDay(bruno);
        assign(ana, TODAY, "T");
        assign(bruno, TODAY, "T");

        var result = ScheduleApi.regenerate(admin, path, "\"0\"", ana);

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(result.getResponse().getHeader("ETag")).isEqualTo("\"1\"");
        assertThat(ScheduleApi.<String>cells(result, ana, "shiftId")).containsOnly(afternoon);
        assertThat(ScheduleApi.<String>cells(result, bruno, "kind").getFirst()).isEqualTo("REST");
        assertThat(ScheduleApi.<String>cells(result, bruno, "shiftId").get(1)).isEqualTo(morning);
    }

    @Test
    void shouldSpreadBreaksAroundThoseOfTheOtherEmployees() throws Exception {
        var bothBefore = List.of(breakOn(admin.get(path), ana), breakOn(admin.get(path), bruno));

        var result = ScheduleApi.regenerate(admin, path, "\"0\"", ana);

        assertThat(bothBefore).containsExactly("09:00", "09:15");
        assertThat(breakOn(result, ana)).isEqualTo("09:00");
        assertThat(breakOn(result, bruno)).isEqualTo("09:15");
    }

    @Test
    void shouldRefuseStaleMissingOrUnknownInput() throws Exception {
        var missing = ScheduleApi.regenerate(admin, path, null, ana);
        var unknown = ScheduleApi.regenerate(admin, path, "\"0\"", UUID.randomUUID());
        var nobody = ScheduleApi.regenerate(admin, path, "\"0\"");
        ScheduleApi.regenerate(admin, path, "\"0\"", ana);
        var stale = ScheduleApi.regenerate(admin, path, "\"0\"", ana);

        assertThat(List.of(missing, unknown, nobody, stale)).extracting(result -> result.getResponse().getStatus())
                .containsExactly(428, 404, 400, 412);
    }

    private void editFirstDay(UUID employeeId) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("DELETE FROM day_assignments WHERE employee_id = ? AND date = DATE '2027-02-01'")
                    .param(employeeId).update();
            jdbcClient.sql("INSERT INTO day_assignments (id, company_id, schedule_id, employee_id, date, kind) "
                    + "SELECT gen_random_uuid(), company_id, id, ?, DATE '2027-02-01', 'REST' FROM monthly_schedules "
                    + "WHERE department_id = ?").params(employeeId, pista).update();
        });
    }

    private static String breakOn(MvcResult grid, UUID employeeId) {
        return ScheduleApi.<String>cells(grid, employeeId, "breakStart").getFirst();
    }
}
