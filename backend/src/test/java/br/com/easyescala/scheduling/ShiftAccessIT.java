package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.ShiftApi;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ShiftAccessIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Test
    void shouldLetManagerReadShiftsButHideWrites() throws Exception {
        var admin = identity.companyAdmin();
        var email = IdentityFixture.uniqueEmail();
        identity.grant(admin.companyId(), identity.member(email).getId(), Role.MANAGER);
        ShiftApi.create(client(admin.email()), ShiftApi.MORNING);
        var manager = client(email);

        var list = manager.get(ShiftApi.BASE_PATH);
        var create = ShiftApi.create(manager, ShiftApi.MORNING.replace("\"M\"", "\"T\""));

        assertThat(list.getResponse().getStatus()).isEqualTo(200);
        assertThat(create.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldTreatShiftOfAnotherCompanyAsMissing() throws Exception {
        var clientB = client(identity.companyAdmin().email());
        String shiftOfB = Json.read(ShiftApi.create(clientB, ShiftApi.MORNING), "$.id");
        var clientA = client(identity.companyAdmin().email());

        var archive = clientA.post(ShiftApi.BASE_PATH + "/" + shiftOfB + "/archive", "");
        var update = ShiftApi.update(clientA, shiftOfB, ShiftApi.MORNING, "\"0\"");

        assertThat(archive.getResponse().getStatus()).isEqualTo(404);
        assertThat(update.getResponse().getStatus()).isEqualTo(404);
        assertThat(Json.<List<String>>read(clientA.get(ShiftApi.BASE_PATH), "$[*].id")).isEmpty();
    }

    private ApiClient client(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }
}
