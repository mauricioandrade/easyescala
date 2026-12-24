package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class HolidayIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    private ApiClient admin;
    private UUID principal;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        principal = StructureApi.defaultEstablishmentId(admin);
    }

    @Test
    void shouldListNationalHolidaysIncludingGoodFridayWhenCompanyIsNew() throws Exception {
        var result = HolidayApi.list(admin, principal, 2027);

        List<String> dates = Json.read(result, "$[?(@.scope == 'NATIONAL')].date");
        assertThat(dates).hasSize(10).contains("2027-01-01", "2027-03-26", "2027-12-25");
    }

    @Test
    void shouldShowMunicipalHolidayOnlyInItsEstablishmentWhenCreated() throws Exception {
        var branch = StructureApi.establishmentId(admin, "Filial");

        var created = HolidayApi.create(admin, principal, "2027-06-24");

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<List<String>>read(HolidayApi.list(admin, principal, 2027), "$[*].date"))
                .contains("2027-06-24");
        assertThat(Json.<List<String>>read(HolidayApi.list(admin, branch, 2027), "$[*].date"))
                .doesNotContain("2027-06-24");
    }

    @Test
    void shouldRefuseRepeatedDateWhenEstablishmentAlreadyHasHoliday() throws Exception {
        HolidayApi.create(admin, principal, "2027-06-24");

        var repeated = HolidayApi.create(admin, principal, "2027-06-24");

        assertThat(repeated.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(repeated, "$.type")).endsWith("/holiday-exists");
    }

    @Test
    void shouldRefuseLocalHolidayWhenDateIsNationalHoliday() throws Exception {
        var christmas = HolidayApi.create(admin, principal, "2027-12-25");

        assertThat(christmas.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(christmas, "$.type")).endsWith("/national-holiday");
    }

    @Test
    void shouldRemoveLocalHolidayWhenDeleted() throws Exception {
        String id = Json.read(HolidayApi.create(admin, principal, "2027-06-24"), "$.id");

        var deleted = admin.delete("/api/v1/holidays/" + id);

        assertThat(deleted.getResponse().getStatus()).isEqualTo(204);
        assertThat(Json.<List<String>>read(HolidayApi.list(admin, principal, 2027), "$[*].date"))
                .doesNotContain("2027-06-24");
    }
}
