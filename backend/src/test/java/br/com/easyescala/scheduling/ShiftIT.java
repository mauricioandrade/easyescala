package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ShiftApi;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ShiftIT extends ApiIntegrationTest {

    private static final String NIGHT = """
            {"code":"n","name":"Noite","start":"22:00","end":"06:00","breakMinutes":60,"breakSlots":["02:00"]}
            """;

    @Autowired
    private IdentityFixture identity;
    private ApiClient admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldCreateShiftWithSundayTimesAndBreakSlots() throws Exception {
        var created = ShiftApi.create(admin, ShiftApi.MORNING);

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(created.getResponse().getHeader("ETag")).isEqualTo("\"0\"");
        assertThat(Json.<String>read(created, "$.sundayStart")).isEqualTo("06:00");
        assertThat(Json.<List<String>>read(created, "$.breakSlots")).containsExactly("09:00", "09:15");
        assertThat(Json.<List<String>>read(admin.get(ShiftApi.BASE_PATH), "$[*].code")).containsExactly("M");
    }

    @Test
    void shouldStoreCodeInUpperCaseWhenShiftCrossesMidnight() throws Exception {
        var created = ShiftApi.create(admin, NIGHT);

        assertThat(Json.<String>read(created, "$.code")).isEqualTo("N");
        assertThat(Json.<String>read(created, "$.end")).isEqualTo("06:00");
    }

    @Test
    void shouldCreateTwentyFourHourShiftWhenEndEqualsStart() throws Exception {
        var wholeDay = NIGHT.replace("\"06:00\"", "\"22:00\",\"sundayStart\":\"07:00\",\"sundayEnd\":\"07:00\"");

        var created = ShiftApi.create(admin, wholeDay);

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<String>read(created, "$.end")).isEqualTo("22:00");
    }

    @Test
    void shouldRefuseRepeatedCode() throws Exception {
        ShiftApi.create(admin, ShiftApi.MORNING);

        var repeated = ShiftApi.create(admin, ShiftApi.MORNING.replace("Manhã", "Outro"));

        assertThat(repeated.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(repeated, "$.type")).endsWith("/shift-code-taken");
    }

    @Test
    void shouldRequireCurrentVersionWhenUpdatingShift() throws Exception {
        String id = Json.read(ShiftApi.create(admin, NIGHT), "$.id");
        var renamed = NIGHT.replace("Noite", "Madrugada");

        var missing = ShiftApi.update(admin, id, renamed, null);
        var updated = ShiftApi.update(admin, id, renamed, "\"0\"");
        var stale = ShiftApi.update(admin, id, renamed, "\"0\"");

        assertThat(missing.getResponse().getStatus()).isEqualTo(428);
        assertThat(updated.getResponse().getStatus()).isEqualTo(200);
        assertThat(updated.getResponse().getHeader("ETag")).isEqualTo("\"1\"");
        assertThat(stale.getResponse().getStatus()).isEqualTo(412);
    }

    @Test
    void shouldMoveShiftBetweenListsWhenArchivedAndReactivated() throws Exception {
        String id = Json.read(ShiftApi.create(admin, NIGHT), "$.id");

        admin.post(ShiftApi.BASE_PATH + "/" + id + "/archive", "");
        var archived = admin.get(ShiftApi.BASE_PATH + "?status=ARCHIVED");
        var active = admin.get(ShiftApi.BASE_PATH);
        var reactivated = admin.post(ShiftApi.BASE_PATH + "/" + id + "/reactivate", "");

        assertThat(Json.<List<String>>read(archived, "$[*].code")).containsExactly("N");
        assertThat(Json.<List<String>>read(active, "$[*].code")).isEmpty();
        assertThat(Json.<Boolean>read(reactivated, "$.archived")).isFalse();
    }
}
