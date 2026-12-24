package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScheduleGenerationIT extends ScheduleIntegrationTest {

    private static final String FOURTEEN_DAYS = "TMMMM-MMTTTT-T";

    @Test
    void shouldGenerateMonthFromFourteenDayCycleWithSundayTimes() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, TODAY, FOURTEEN_DAYS);

        var created = ScheduleApi.generate(admin, pista, FEBRUARY);

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(created.getResponse().getHeader("ETag")).isEqualTo("\"0\"");
        assertThat(Json.<String>read(created, "$.status")).isEqualTo("DRAFT");
        assertThat(ScheduleApi.<String>cells(created, ana, "shiftId").subList(0, 14)).containsExactly(morning,
                morning, morning, null, morning, morning, afternoon, afternoon, afternoon, afternoon, null,
                afternoon, afternoon, morning);
        assertThat(ScheduleApi.<String>cells(created, ana, "start").get(13)).isEqualTo("06:00");
        assertThat(ScheduleApi.<String>cells(created, ana, "breakStart").getFirst()).isEqualTo("09:00");
    }

    @Test
    void shouldReturnSavedGridWithTotalsWhenReadAgain() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, TODAY, FOURTEEN_DAYS);
        var created = ScheduleApi.generate(admin, pista, FEBRUARY);

        var read = ScheduleApi.get(admin, pista, FEBRUARY);

        assertThat(read.getResponse().getContentAsString()).isEqualTo(created.getResponse().getContentAsString());
        assertThat(Json.<List<Integer>>read(read, "$.rows[0].totals.weeks[*].minutes").getFirst()).isEqualTo(6 * 420);
        assertThat(Json.<List<Object>>read(read, "$.days")).hasSize(28);
    }

    @Test
    void shouldLockDaysBeforeAdmissionAndLeaveDaysWithoutPatternUnset() throws Exception {
        var bruno = employee("Bruno", LocalDate.parse("2027-02-15"));

        var grid = ScheduleApi.generate(admin, pista, FEBRUARY);

        var locks = ScheduleApi.<String>cells(grid, bruno, "locked");
        var kinds = ScheduleApi.<String>cells(grid, bruno, "kind");
        assertThat(locks.subList(0, 14)).containsOnly("BEFORE_ADMISSION");
        assertThat(kinds.subList(0, 14)).containsOnlyNulls();
        assertThat(locks.subList(14, 28)).containsOnlyNulls();
        assertThat(kinds.subList(14, 28)).isEqualTo(Collections.nCopies(14, "UNSET"));
    }

    @Test
    void shouldWarnAboutRestAcrossTheTurnOfTheMonth() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, LocalDate.parse("2027-01-31"), "TM-----");
        var withoutJanuary = ScheduleApi.generate(admin, pista, FEBRUARY);
        ScheduleApi.generate(admin, pista, "2027-01");

        var withJanuary = ScheduleApi.get(admin, pista, FEBRUARY);

        var firstDates = List.of("2027-01-31", "2027-02-01");
        assertThat(ScheduleApi.<List<String>>violations(withoutJanuary, "INTER_SHIFT_REST", "dates"))
                .doesNotContain(firstDates);
        assertThat(ScheduleApi.<List<String>>violations(withJanuary, "INTER_SHIFT_REST", "dates"))
                .contains(firstDates);
        assertThat(ScheduleApi.<Integer>violations(withJanuary, "INTER_SHIFT_REST", "facts.restMinutes"))
                .first().isEqualTo(8 * 60);
    }

    @Test
    void shouldCountSundaysOfThePreviousMonth() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, TODAY, "M");
        ScheduleApi.generate(admin, pista, "2027-01");

        var grid = ScheduleApi.generate(admin, pista, FEBRUARY);

        assertThat(ScheduleApi.<Integer>violations(grid, "SUNDAY_OFF", "facts.sundaysWorked")).containsExactly(8);
    }
}
