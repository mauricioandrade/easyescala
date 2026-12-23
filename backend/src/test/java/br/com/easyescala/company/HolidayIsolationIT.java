package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.HolidayApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class HolidayIsolationIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldTreatEstablishmentAndHolidayOfAnotherCompanyAsMissing() throws Exception {
        var clientB = adminClient(identity.companyAdmin().email());
        var establishmentOfB = StructureApi.defaultEstablishmentId(clientB);
        String holidayOfB = Json.read(HolidayApi.create(clientB, establishmentOfB, "2027-06-24"), "$.id");
        var clientA = adminClient(identity.companyAdmin().email());

        var list = HolidayApi.list(clientA, establishmentOfB, 2027);
        var create = HolidayApi.create(clientA, establishmentOfB, "2027-06-29");
        var delete = clientA.delete("/api/v1/holidays/" + holidayOfB);

        assertThat(list.getResponse().getStatus()).isEqualTo(404);
        assertThat(create.getResponse().getStatus()).isEqualTo(404);
        assertThat(delete.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldLetManagerListButHideHolidayWrites() throws Exception {
        var admin = identity.companyAdmin();
        var email = IdentityFixture.uniqueEmail();
        identity.grant(admin.companyId(), identity.member(email).getId(), Role.MANAGER);
        var establishment = StructureApi.defaultEstablishmentId(adminClient(admin.email()));
        var manager = adminClient(email);

        var list = HolidayApi.list(manager, establishment, 2027);
        var create = HolidayApi.create(manager, establishment, "2027-06-24");

        assertThat(list.getResponse().getStatus()).isEqualTo(200);
        assertThat(create.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideHolidayRowsOfAnotherCompanyAtDatabaseLevel() throws Exception {
        var adminB = identity.companyAdmin();
        var clientB = adminClient(adminB.email());
        HolidayApi.create(clientB, StructureApi.defaultEstablishmentId(clientB), "2027-06-24");
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), identity.companyAdmin().companyId()));

        var visible = jdbcClient.sql("SELECT count(*) FROM establishment_holidays WHERE company_id = ?")
                .param(adminB.companyId()).query(Long.class).single();

        assertThat(visible).isZero();
    }

    private ApiClient adminClient(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }
}
