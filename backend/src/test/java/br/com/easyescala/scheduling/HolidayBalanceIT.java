package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.HolidayBalanceApi;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

class HolidayBalanceIT extends ScheduleIntegrationTest {

    private static final String HOLIDAY = "2027-02-09";
    private UUID carla;

    @BeforeEach
    void createEmployee() throws Exception {
        carla = employee("Carla", TODAY);
        HolidayApi.create(admin, establishment, HOLIDAY);
    }

    @Test
    void shouldStartFromTheInformedOpening() throws Exception {
        var before = HolidayBalanceApi.get(admin, carla);
        HolidayBalanceApi.open(admin, carla, 5, 5);

        var opened = HolidayBalanceApi.open(admin, carla, 2, 3);

        assertThat(Json.<Object>read(before, "$.opening")).isNull();
        assertThat(balance(before)).isZero();
        assertThat(balance(opened)).isEqualTo(2);
        assertThat(Json.<Integer>read(opened, "$.workedInYear")).isEqualTo(3);
        assertThat(Json.<String>read(opened, "$.opening.note")).isEqualTo("planilha antiga");
    }

    @Test
    void shouldAddWorkedHolidayAndSubtractHolidayOff() throws Exception {
        assign(carla, TODAY, "M");
        var worked = ScheduleApi.generate(admin, pista, FEBRUARY);
        var afterWork = HolidayBalanceApi.get(admin, carla);
        var compensated = ScheduleApi.edit(admin, ScheduleApi.path(pista, FEBRUARY), "\"0\"",
                ScheduleApi.off(carla, "2027-02-11", "HOLIDAY_OFF"));
        var afterDayOff = HolidayBalanceApi.get(admin, carla);

        assertThat(rowBalance(worked)).containsExactly(1);
        assertThat(balance(afterWork)).isEqualTo(1);
        assertThat(rowBalance(compensated)).containsExactly(0);
        assertThat(balance(afterDayOff)).isZero();
        assertThat(Json.<List<String>>read(afterDayOff, "$.entries[*].type"))
                .containsExactly("HOLIDAY_WORKED", "DAY_OFF");
    }

    @Test
    void shouldIgnoreHolidayScheduledInDepartmentTheEmployeeLeft() throws Exception {
        assign(carla, TODAY, "M");
        ScheduleApi.generate(admin, pista, FEBRUARY);
        var caixa = StructureApi.departmentId(admin, establishment, "Caixa");
        var etag = EmploymentApi.etag(admin.get("/api/v1/employees/" + carla));
        EmployeeApi.transfer(admin, carla, caixa, LocalDate.parse("2027-02-05"), etag);

        var balance = HolidayBalanceApi.get(admin, carla);

        assertThat(balance(balance)).isZero();
    }

    @Test
    void shouldLetManagerReadButNotOpenBalances() throws Exception {
        var manager = managerOf(pista);
        var outsider = client(identity.companyAdmin().email());

        assertThat(List.of(HolidayBalanceApi.get(manager, carla), HolidayBalanceApi.open(manager, carla, 1, 1),
                HolidayBalanceApi.get(outsider, carla), HolidayBalanceApi.open(outsider, carla, 1, 1),
                HolidayBalanceApi.open(admin, carla, -1, 0)))
                .extracting(result -> result.getResponse().getStatus()).containsExactly(200, 404, 404, 404, 400);
    }

    private static int balance(MvcResult result) {
        return Json.<Integer>read(result, "$.balance");
    }

    private static List<Integer> rowBalance(MvcResult grid) {
        return Json.read(grid, "$.rows[*].holidayBalance");
    }
}
