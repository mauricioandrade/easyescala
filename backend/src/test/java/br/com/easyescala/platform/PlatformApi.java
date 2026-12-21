package br.com.easyescala.platform;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

final class PlatformApi {

    static final String COMPANIES = "/api/v1/platform/companies";

    private PlatformApi() {
    }

    static ApiClient loginAsPlatformAdmin(IdentityFixture identity, ApiClient client) throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.platformAdmin(email);
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }

    static String companyJson(String cnpj, String legalName, String adminEmail) {
        return """
                {"cnpj":"%s","legalName":"%s","tradeName":"%s Fantasia","state":"pe","city":"Recife",
                 "plan":"Básico","maxActiveEmployees":25,"trialDays":30,
                 "admin":{"name":"Ana Admin","email":"%s"}}
                """.formatted(cnpj, legalName, legalName, adminEmail);
    }

    static MvcResult create(ApiClient client, String legalName) throws Exception {
        return client.post(COMPANIES, companyJson(CnpjFixture.random(), legalName, IdentityFixture.uniqueEmail()));
    }

    static UUID createdId(MvcResult result) {
        return UUID.fromString(Json.read(result, "$.id"));
    }

    static MvcResult patchSubscription(ApiClient client, UUID companyId, String ifMatch, String json) throws Exception {
        var headers = new HttpHeaders();
        if (ifMatch != null) {
            headers.setIfMatch(ifMatch);
        }
        return client.patch(COMPANIES + "/" + companyId + "/subscription", json, headers);
    }

    static String etag(ApiClient client, UUID companyId) throws Exception {
        return client.get(COMPANIES + "/" + companyId).getResponse().getHeader(HttpHeaders.ETAG);
    }
}
