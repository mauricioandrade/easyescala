package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.PatternApi;
import br.com.easyescala.support.PatternApi.Assignment;
import br.com.easyescala.support.ScheduleApi;
import br.com.easyescala.support.ShiftApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class SchedulingIsolationIT extends ScheduleIntegrationTest {

    private static final String SETTINGS = "/api/v1/schedule-settings";
    private static final String COMMERCE = "{\"weekStart\":\"SATURDAY\",\"commerce\":true}";
    private static final String HOLIDAY = "2027-02-09";
    private UUID ana;
    private String pattern;
    private ApiClient outsider;

    @BeforeEach
    void createSchedule() throws Exception {
        ana = employee("Ana", TODAY);
        pattern = PatternApi.createId(admin, "Frentistas", morning);
        HolidayApi.create(admin, establishment, HOLIDAY);
        ScheduleApi.generate(admin, pista, FEBRUARY);
        outsider = client(identity.companyAdmin().email());
    }

    @Test
    void shouldHidePatternsFromAnotherCompany() throws Exception {
        var path = PatternApi.BASE_PATH + "/" + pattern;

        assertHidden(outsider.put(path, PatternApi.json("Outro", (String) null), firstVersion()),
                outsider.post(path + "/archive", ""), outsider.post(path + "/reactivate", ""));
    }

    @Test
    void shouldHideHolidayQueueAndPreviewFromAnotherCompany() throws Exception {
        var assignment = Assignment.from(pattern, TODAY);

        assertHidden(outsider.get(ScheduleApi.path(pista, FEBRUARY) + "/holiday-queue?date=" + HOLIDAY),
                PatternApi.preview(outsider, ana, assignment));
    }

    @Test
    void shouldHideSetupWritesFromManager() throws Exception {
        var manager = managerOf(pista);
        var path = PatternApi.BASE_PATH + "/" + pattern;

        assertHidden(manager.put(SETTINGS, COMMERCE, firstVersion()),
                manager.put(path, PatternApi.json("Outro", (String) null), firstVersion()),
                manager.post(path + "/archive", ""), manager.post(path + "/reactivate", ""),
                manager.post(ShiftApi.BASE_PATH + "/" + morning + "/reactivate", ""));
    }

    @Test
    void shouldKeepSettingsOfEachCompanyApart() throws Exception {
        admin.put(SETTINGS, COMMERCE, firstVersion());

        var other = outsider.get(SETTINGS);

        assertThat(other.getResponse().getContentAsString()).contains("MONDAY").doesNotContain("SATURDAY");
    }

    private static HttpHeaders firstVersion() {
        var headers = new HttpHeaders();
        headers.setIfMatch("\"0\"");
        return headers;
    }

    private static void assertHidden(MvcResult... results) {
        assertThat(List.of(results)).extracting(result -> result.getResponse().getStatus()).containsOnly(404);
    }
}
