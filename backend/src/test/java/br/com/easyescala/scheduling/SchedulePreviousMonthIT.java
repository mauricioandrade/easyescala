package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import org.junit.jupiter.api.Test;

class SchedulePreviousMonthIT extends ScheduleIntegrationTest {

    private static final String JANUARY = "2027-01";

    @Test
    void shouldBeFalseWhenDepartmentHasNoScheduleInThePreviousMonth() throws Exception {
        var generated = ScheduleApi.generate(admin, pista, FEBRUARY);
        var read = ScheduleApi.get(admin, pista, FEBRUARY);

        assertThat(ScheduleApi.previousMonthScheduled(generated)).isFalse();
        assertThat(ScheduleApi.previousMonthScheduled(read)).isFalse();
    }

    @Test
    void shouldBeFalseWhenOnlyAnotherDepartmentHasThePreviousMonth() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");
        ScheduleApi.generate(admin, caixa, JANUARY);

        var grid = ScheduleApi.generate(admin, pista, FEBRUARY);

        assertThat(ScheduleApi.previousMonthScheduled(grid)).isFalse();
    }

    @Test
    void shouldBeTrueWhenThePreviousMonthIsDraftOrPublished() throws Exception {
        ScheduleApi.generate(admin, pista, JANUARY);
        var afterDraft = ScheduleApi.generate(admin, pista, FEBRUARY);

        var published = ScheduleApi.publish(admin, ScheduleApi.path(pista, JANUARY), "\"0\"", List.of());
        var afterPublished = ScheduleApi.get(admin, pista, FEBRUARY);

        assertThat(published.getResponse().getStatus()).isEqualTo(200);
        assertThat(ScheduleApi.previousMonthScheduled(afterDraft)).isTrue();
        assertThat(ScheduleApi.previousMonthScheduled(afterPublished)).isTrue();
    }

    @Test
    void shouldKeepTheValueWhenEditingRegeneratingAndPublishing() throws Exception {
        var ana = employee("Ana", TODAY);
        ScheduleApi.generate(admin, pista, JANUARY);
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var path = ScheduleApi.path(pista, FEBRUARY);

        var edited = ScheduleApi.edit(admin, path, "\"0\"", ScheduleApi.off(ana, "2027-02-01", "REST"));
        var regenerated = ScheduleApi.regenerate(admin, path, "\"1\"", ana);
        var published = ScheduleApi.publish(admin, path, "\"2\"", List.of());

        assertThat(List.of(edited, regenerated, published)).allSatisfy(grid -> {
            assertThat(grid.getResponse().getStatus()).isEqualTo(200);
            assertThat(ScheduleApi.previousMonthScheduled(grid)).isTrue();
        });
    }

    @Test
    void shouldPublishTheFirstMonthWithoutAskingForConfirmation() throws Exception {
        ScheduleApi.generate(admin, pista, FEBRUARY);

        var published = ScheduleApi.publish(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"", List.of());

        assertThat(published.getResponse().getStatus()).isEqualTo(200);
        assertThat(ScheduleApi.previousMonthScheduled(published)).isFalse();
    }
}
