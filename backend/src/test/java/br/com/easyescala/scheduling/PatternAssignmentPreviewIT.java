package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.PatternApi;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

class PatternAssignmentPreviewIT extends ScheduleIntegrationTest {

    private UUID ana;
    private String pattern;

    @BeforeEach
    void createPattern() throws Exception {
        ana = employee("Ana", TODAY);
        pattern = PatternApi.createId(admin, "5x2 dobrado", morning, morning, morning, morning, null, morning,
                morning, morning, morning, null, null, null);
    }

    @Test
    void shouldWarnWhenOverridesMakeNineDaysInARow() throws Exception {
        var plain = preview(admin, "2027-02-01", "[]");
        var adjusted = preview(admin, "2027-02-01", "[{\"position\":4,\"shiftId\":\"%s\"}]".formatted(morning));

        assertThat(ScheduleApi.<Object>violations(plain, "CONSECUTIVE_WORK_DAYS", "code")).isEmpty();
        assertThat(Json.<List<Integer>>read(adjusted,
                "$.violations[?(@.code == 'CONSECUTIVE_WORK_DAYS')].facts.workDays")).contains(9);
        assertThat(Json.<List<String>>read(adjusted, "$.days[*].date")).hasSize(28).startsWith("2027-02-01")
                .endsWith("2027-02-28");
    }

    @Test
    void shouldTellOnceTheProblemThatCrossesTheMonth() throws Exception {
        var result = preview(admin, "2027-02-24", "[{\"position\":4,\"shiftId\":\"%s\"}]".formatted(morning));

        assertThat(ScheduleApi.<List<String>>violations(result, "CONSECUTIVE_WORK_DAYS", "dates"))
                .extracting(List::getFirst).containsExactly("2027-02-24", "2027-03-08");
    }

    @Test
    void shouldSaveNothingAndRespectTheScope() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");

        preview(admin, "2027-02-01", "[]");
        var hidden = preview(managerOf(caixa), "2027-02-01", "[]");
        var past = preview(admin, "2027-01-01", "[]");

        assertThat(Json.<List<Object>>read(admin.get(PatternApi.assignmentsPath(ana)), "$")).isEmpty();
        assertProblem(hidden, 404, "/not-found");
        assertProblem(past, 422, "/valid-from-in-past");
    }

    private MvcResult preview(ApiClient client, String validFrom, String overrides) throws Exception {
        return client.post(PatternApi.assignmentsPath(ana) + "/preview", """
                {"patternId":"%s","anchorDate":"%s","validFrom":"%s","overrides":%s}
                """.formatted(pattern, validFrom, validFrom, overrides));
    }
}
