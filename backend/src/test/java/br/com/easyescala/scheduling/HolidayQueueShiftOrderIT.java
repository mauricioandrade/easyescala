package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.CoverageApi;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.ShiftApi;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class HolidayQueueShiftOrderIT extends ScheduleIntegrationTest {

    private static final String HOLIDAY = "2027-02-16";

    @Test
    void shouldFillShiftsInTheOrderOfTheirCodes() throws Exception {
        var ana = employee("Ana", TODAY);
        var byCode = new ArrayList<String>();
        for (var code : List.of("A", "B", "C")) {
            var json = ShiftApi.MORNING.replace("\"M\"", "\"%s\"".formatted(code));
            byCode.add(Json.read(ShiftApi.create(admin, json), "$.id"));
        }
        byCode.add(morning.toString());
        CoverageApi.save(admin, pista, byCode.stream().map(id -> CoverageApi.of(id, 1)).toArray(String[]::new));
        HolidayApi.create(admin, establishment, HOLIDAY);
        ScheduleApi.generate(admin, pista, FEBRUARY);

        var queue = admin.get(ScheduleApi.path(pista, FEBRUARY) + "/holiday-queue?date=" + HOLIDAY);

        assertThat(Json.<List<String>>read(queue, "$.byShift[*].shiftId")).isEqualTo(byCode);
        assertThat(Json.<List<String>>read(queue, "$.byShift[0].suggested")).containsExactly(ana.toString());
    }
}
