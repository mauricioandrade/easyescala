package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.BillingTestSupport;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class StructureAccessIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private SubscriptionService subscriptionService;

    @Test
    void shouldTreatStructureOfAnotherCompanyAsMissing() throws Exception {
        var clientB = newClient();
        clientB.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var establishmentOfB = StructureApi.establishmentId(clientB, "Centro B");
        var departmentOfB = StructureApi.departmentId(clientB, establishmentOfB, "Caixa B");
        var clientA = newClient();
        clientA.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);

        var update = clientA.put("/api/v1/establishments/" + establishmentOfB,
                "{\"name\":\"X\",\"state\":\"PE\",\"city\":\"Y\"}");
        var archive = clientA.post("/api/v1/departments/" + departmentOfB + "/archive", "");
        var department = StructureApi.createDepartment(clientA, establishmentOfB, "Intruso");

        assertThat(update.getResponse().getStatus()).isEqualTo(404);
        assertThat(archive.getResponse().getStatus()).isEqualTo(404);
        assertThat(department.getResponse().getStatus()).isEqualTo(404);
        assertThat(Json.<List<String>>read(clientA.get("/api/v1/departments"), "$[*].name")).containsExactly("Geral");
    }

    @Test
    void shouldForbidStructureWritesButAllowDepartmentOptionsForManager() throws Exception {
        var admin = identity.companyAdmin();
        var email = IdentityFixture.uniqueEmail();
        identity.grant(admin.companyId(), identity.member(email).getId(), Role.MANAGER);
        var manager = newClient();
        manager.login(email, IdentityFixture.PASSWORD);

        var create = StructureApi.createEstablishment(manager, "Centro");
        var options = manager.get("/api/v1/departments");

        assertThat(create.getResponse().getStatus()).isEqualTo(403);
        assertThat(options.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldRefuseStructureWritesWhenSubscriptionIsSuspended() throws Exception {
        var admin = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptionService, admin.companyId(), 30);
        BillingTestSupport.changeStatus(subscriptionService, admin.companyId(), SubscriptionStatus.SUSPENDED);
        var client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);

        var response = StructureApi.createEstablishment(client, "Centro");

        assertThat(response.getResponse().getStatus()).isEqualTo(403);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/subscription-suspended");
    }
}
