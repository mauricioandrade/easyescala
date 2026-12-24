package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

class ScheduleAvailabilityIT extends ScheduleIntegrationTest {

    @Test
    void shouldSplitTransferredEmployeeBetweenBothSchedules() throws Exception {
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");
        var carla = employee("Carla", TODAY);
        assign(carla, TODAY, "M");
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + carla));
        EmployeeApi.transfer(admin, carla, caixa, LocalDate.parse("2027-02-10"), etag);

        var inPista = ScheduleApi.generate(admin, pista, FEBRUARY);
        var inCaixa = ScheduleApi.generate(admin, caixa, FEBRUARY);

        assertThat(ScheduleApi.<String>cells(inPista, carla, "locked").subList(9, 28))
                .containsOnly("OTHER_DEPARTMENT");
        assertThat(ScheduleApi.<String>cells(inPista, carla, "shiftId").subList(0, 9)).containsOnly(morning);
        assertThat(ScheduleApi.<String>cells(inCaixa, carla, "locked").subList(0, 9))
                .containsOnly("OTHER_DEPARTMENT");
        assertThat(ScheduleApi.<String>cells(inCaixa, carla, "shiftId").subList(9, 28)).containsOnly(morning);
    }

    @Test
    void shouldLockDaysAfterDismissalRegisteredAfterGeneration() throws Exception {
        var ana = employee("Ana", TODAY);
        assign(ana, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + ana));
        EmploymentApi.dismiss(admin, ana, LocalDate.parse("2027-02-20"), etag);

        var grid = ScheduleApi.get(admin, pista, FEBRUARY);

        assertThat(ScheduleApi.<String>cells(grid, ana, "locked").subList(20, 28)).containsOnly("DISMISSED");
        assertThat(ScheduleApi.<String>cells(grid, ana, "kind").subList(20, 28)).containsOnlyNulls();
    }

    @Test
    void shouldShowHolidayAndCoverageOfTheDepartment() throws Exception {
        assign(employee("Ana", TODAY), TODAY, "M");
        HolidayApi.create(admin, establishment, "2027-02-09");
        var headers = new HttpHeaders();
        headers.setIfMatch(EmploymentApi.etag(admin.get(coveragePath())));
        admin.put(coveragePath(), "[{\"shiftId\":\"%s\",\"weekday\":1,\"saturday\":1,\"sunday\":1,\"holiday\":2}]"
                .formatted(morning), headers);

        var grid = ScheduleApi.generate(admin, pista, FEBRUARY);

        assertThat(Json.<String>read(grid, "$.days[8].dayType")).isEqualTo("HOLIDAY");
        assertThat(Json.<String>read(grid, "$.days[8].holidayName")).isEqualTo("São João");
        assertThat(Json.<Integer>read(grid, "$.coverage[8].required")).isEqualTo(2);
        assertThat(Json.<Integer>read(grid, "$.coverage[8].scheduled")).isEqualTo(1);
        assertThat(Json.<Integer>read(grid, "$.coverage[0].breakGaps[0].working")).isZero();
        assertThat(ScheduleApi.<List<String>>violations(grid, "COVERAGE", "dates"))
                .containsExactly(List.of("2027-02-09"));
    }

    private String coveragePath() {
        return "/api/v1/coverage-requirements?departmentId=" + pista;
    }
}
