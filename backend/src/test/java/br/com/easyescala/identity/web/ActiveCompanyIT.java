package br.com.easyescala.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.company.CompanyService;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IdentityFixture;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ActiveCompanyIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Autowired
    private CompanyService companyService;

    @Test
    void shouldSwitchActiveCompanyWhenUserHasMembershipInBoth() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        var user = identity.member(email);
        var companyA = CompanyFixture.create(companyService);
        var companyB = CompanyFixture.create(companyService);
        identity.grant(companyA.id(), user.getId(), Role.COMPANY_ADMIN);
        identity.grant(companyB.id(), user.getId(), Role.COMPANY_ADMIN);
        var client = newClient();

        var login = client.login(email, IdentityFixture.PASSWORD);
        var switched = client.put("/api/v1/auth/active-company", "{\"companyId\":\"%s\"}".formatted(companyB.id()));
        var session = client.get("/api/v1/auth/session");

        String loginBody = login.getResponse().getContentAsString();
        assertThat((Object) JsonPath.read(loginBody, "$.activeCompanyId")).isNull();
        assertThat(JsonPath.<List<?>>read(loginBody, "$.memberships")).hasSize(2);
        assertThat(switched.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<String>read(session.getResponse().getContentAsString(), "$.activeCompanyId"))
                .isEqualTo(companyB.id().toString());
    }

    @Test
    void shouldReturnNotFoundWhenUserHasNoMembershipInCompany() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.activeMember(email);
        var otherCompany = CompanyFixture.create(companyService);
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);

        var response = client.put("/api/v1/auth/active-company", "{\"companyId\":\"%s\"}".formatted(otherCompany.id()));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }
}
