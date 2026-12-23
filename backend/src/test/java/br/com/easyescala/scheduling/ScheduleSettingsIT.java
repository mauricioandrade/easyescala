package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

class ScheduleSettingsIT extends ApiIntegrationTest {

    private static final String PATH = "/api/v1/schedule-settings";
    private static final String SATURDAY_COMMERCE = "{\"weekStart\":\"SATURDAY\",\"commerce\":true}";

    @Autowired
    private IdentityFixture identity;
    private ApiClient admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldReturnMondayAndNotCommerceWhenCompanyNeverSavedSettings() throws Exception {
        var settings = admin.get(PATH);

        assertThat(settings.getResponse().getHeader("ETag")).isEqualTo("\"0\"");
        assertThat(Json.<String>read(settings, "$.weekStart")).isEqualTo("MONDAY");
        assertThat(Json.<Boolean>read(settings, "$.commerce")).isFalse();
    }

    @Test
    void shouldSaveSaturdayAndCommerceWhenVersionIsCurrent() throws Exception {
        var saved = admin.put(PATH, SATURDAY_COMMERCE, ifMatch("\"0\""));
        var stale = admin.put(PATH, SATURDAY_COMMERCE, ifMatch("\"0\""));
        var again = admin.put(PATH, SATURDAY_COMMERCE.replace("true", "false"), ifMatch("\"1\""));

        assertThat(saved.getResponse().getHeader("ETag")).isEqualTo("\"1\"");
        assertThat(Json.<String>read(admin.get(PATH), "$.weekStart")).isEqualTo("SATURDAY");
        assertThat(stale.getResponse().getStatus()).isEqualTo(412);
        assertThat(again.getResponse().getHeader("ETag")).isEqualTo("\"2\"");
        assertThat(Json.<Boolean>read(again, "$.commerce")).isFalse();
    }

    private static HttpHeaders ifMatch(String etag) {
        var headers = new HttpHeaders();
        headers.setIfMatch(etag);
        return headers;
    }
}
