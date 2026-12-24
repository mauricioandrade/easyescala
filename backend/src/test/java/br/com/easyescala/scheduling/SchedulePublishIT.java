package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.KnownWarningApi;
import br.com.easyescala.support.ScheduleApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class SchedulePublishIT extends ScheduleIntegrationTest {

    @Autowired
    private JdbcClient jdbcClient;
    private UUID ana;
    private String path;
    private MvcResult draft;

    @BeforeEach
    void generateDraftWithTwoShortRests() throws Exception {
        ana = employee("Ana", TODAY);
        assign(ana, TODAY, "-");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        path = ScheduleApi.path(pista, FEBRUARY);
        draft = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.work(ana, "2027-02-01", afternoon),
                ScheduleApi.work(ana, "2027-02-02", morning), ScheduleApi.work(ana, "2027-02-08", afternoon),
                ScheduleApi.work(ana, "2027-02-09", morning));
    }

    @Test
    void shouldAskToAcknowledgeEveryLegalWarning() throws Exception {
        var onlyFirst = ScheduleApi.publish(admin, path, "\"1\"", warningKeys().subList(0, 1));
        var none = ScheduleApi.publish(admin, path, "\"1\"", List.of());

        assertProblem(none, 409, "/warnings-not-acknowledged");
        assertThat(Json.<List<String>>read(none, "$.violations[*].key")).isEqualTo(warningKeys()).hasSize(2);
        assertThat(Json.<List<String>>read(onlyFirst, "$.violations[*].key"))
                .isEqualTo(warningKeys().subList(1, 2));
        assertThat(Json.<String>read(admin.get(path), "$.status")).isEqualTo("DRAFT");
    }

    @Test
    void shouldPublishAndKeepAuthorDateAndWarnings() throws Exception {
        var published = ScheduleApi.publish(admin, path, "\"1\"", warningKeys());

        assertThat(published.getResponse().getStatus()).isEqualTo(200);
        assertThat(published.getResponse().getHeader("ETag")).isEqualTo("\"2\"");
        assertThat(Json.<String>read(published, "$.status")).isEqualTo("PUBLISHED");
        assertThat(Json.<String>read(published, "$.publishedBy.id")).isEqualTo(owner.userId().toString());
        assertThat(Json.<String>read(admin.get(path), "$.publishedAt")).startsWith("2027-01-02");
        assertThat(Json.<String>read(admin.get(path), "$.publishedBy.name")).isEqualTo("Maria Teste");
        assertThat(savedWarnings()).isEqualTo(2);
    }

    @Test
    void shouldBeReadOnlyAfterPublishing() throws Exception {
        ScheduleApi.publish(admin, path, "\"1\"", warningKeys());

        assertProblem(ScheduleApi.edit(admin, path, "\"2\"", ScheduleApi.off(ana, "2027-02-01", "REST")), 409,
                "/schedule-published");
        assertProblem(ScheduleApi.regenerate(admin, path, "\"2\"", ana), 409, "/schedule-published");
        assertProblem(ScheduleApi.publish(admin, path, "\"2\"", List.of()), 409, "/schedule-published");
    }

    @Test
    void shouldNotAskAboutKnownWarningUntilItIsRevoked() throws Exception {
        var id = Json.<String>read(KnownWarningApi.create(admin, "INTER_SHIFT_REST", ana), "$.id");
        var known = ScheduleApi.<Boolean>violations(admin.get(path), "INTER_SHIFT_REST", "known");
        KnownWarningApi.revoke(admin, id);
        var refused = ScheduleApi.publish(admin, path, "\"1\"", List.of());
        KnownWarningApi.create(admin, "INTER_SHIFT_REST", ana);

        var published = ScheduleApi.publish(admin, path, "\"1\"", List.of());

        assertThat(known).containsExactly(true, true);
        assertThat(refused.getResponse().getStatus()).isEqualTo(409);
        assertThat(published.getResponse().getStatus()).isEqualTo(200);
        assertThat(savedWarnings()).isEqualTo(2);
    }

    @Test
    void shouldRefuseStaleVersion() throws Exception {
        assertProblem(ScheduleApi.publish(admin, path, "\"0\"", warningKeys()), 412, "/stale-version");
    }

    private List<String> warningKeys() {
        return ScheduleApi.violations(draft, "INTER_SHIFT_REST", "key");
    }

    private int savedWarnings() {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT jsonb_array_length(published_violations) "
                + "FROM monthly_schedules WHERE department_id = ?").param(pista).query(Integer.class).single());
    }
}
