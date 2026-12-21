package br.com.easyescala.platform;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.IdentityFixture;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class PlatformAccessIT extends ApiIntegrationTest {

    private static final String COMPANY = PlatformApi.COMPANIES + "/" + UUID.randomUUID();

    @Autowired
    private IdentityFixture identity;

    static Stream<String> platformRoutes() {
        return Stream.of("GET " + PlatformApi.COMPANIES, "POST " + PlatformApi.COMPANIES, "GET " + COMPANY,
                "PATCH " + COMPANY + "/subscription", "GET " + COMPANY + "/subscription-history",
                "POST " + COMPANY + "/admin-invitation/resend");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("platformRoutes")
    void shouldForbidCompanyAdminOnPlatformRoutes(String route) throws Exception {
        var admin = identity.companyAdmin();
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);

        var result = call(client, route);

        assertThat(result.getResponse().getStatus()).isEqualTo(403);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("platformRoutes")
    void shouldRequireLoginOnPlatformRoutes(String route) throws Exception {
        var client = newClient();

        var result = call(client, route);

        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    private static MvcResult call(ApiClient client, String route) throws Exception {
        var parts = route.split(" ");
        var body = PlatformApi.companyJson(CnpjFixture.random(), "Posto Intruso", IdentityFixture.uniqueEmail());
        var headers = new HttpHeaders();
        headers.setIfMatch("\"0\"");
        return switch (parts[0]) {
            case "GET" -> client.get(parts[1]);
            case "POST" -> client.post(parts[1], body);
            case "PATCH" -> client.patch(parts[1], "{\"status\":\"ACTIVE\",\"note\":\"x\"}", headers);
            default -> throw new IllegalArgumentException(route);
        };
    }
}
