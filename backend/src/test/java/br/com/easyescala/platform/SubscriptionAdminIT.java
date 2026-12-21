package br.com.easyescala.platform;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SubscriptionAdminIT extends ApiIntegrationTest {

    private static final String ACTIVATE =
            "{\"status\":\"ACTIVE\",\"maxActiveEmployees\":40,\"note\":\"Contrato assinado\"}";

    @Autowired
    private IdentityFixture identity;

    private ApiClient client;
    private UUID companyId;

    @BeforeEach
    void setUp() throws Exception {
        client = PlatformApi.loginAsPlatformAdmin(identity, newClient());
        companyId = PlatformApi.createdId(PlatformApi.create(client, "Posto Assinatura"));
    }

    @Test
    void shouldChangeSubscriptionAndRecordHistoryWhenIfMatchIsCurrent() throws Exception {
        var etag = PlatformApi.etag(client, companyId);

        var changed = PlatformApi.patchSubscription(client, companyId, etag, ACTIVATE);

        assertThat(changed.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(changed, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<Integer>read(changed, "$.maxActiveEmployees")).isEqualTo(40);
        assertThat(changed.getResponse().getHeader("ETag")).isNotEqualTo(etag);
        var history = client.get(PlatformApi.COMPANIES + "/" + companyId + "/subscription-history");
        assertThat(Json.<String>read(history, "$.content[0].note")).isEqualTo("Contrato assinado");
        assertThat(Json.<String>read(history, "$.content[0].changes.status.from")).isEqualTo("TRIAL");
        assertThat(Json.<String>read(history, "$.content[0].changes.status.to")).isEqualTo("ACTIVE");
        assertThat(Json.<String>read(history, "$.content[0].changedByName")).isEqualTo("Admin Plataforma");
        assertThat(Json.<List<?>>read(history, "$.content")).hasSize(2);
    }

    @Test
    void shouldRequireIfMatchWhenChangingSubscription() throws Exception {
        var result = PlatformApi.patchSubscription(client, companyId, null, ACTIVATE);

        assertThat(result.getResponse().getStatus()).isEqualTo(428);
    }

    @Test
    void shouldRejectStaleIfMatchWhenSubscriptionChangedMeanwhile() throws Exception {
        var staleEtag = PlatformApi.etag(client, companyId);
        PlatformApi.patchSubscription(client, companyId, staleEtag, ACTIVATE);

        var result = PlatformApi.patchSubscription(client, companyId, staleEtag,
                "{\"status\":\"SUSPENDED\",\"note\":\"Inadimplência\"}");

        assertThat(result.getResponse().getStatus()).isEqualTo(412);
        var current = client.get(PlatformApi.COMPANIES + "/" + companyId);
        assertThat(Json.<String>read(current, "$.status")).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRejectChangeWithoutNote() throws Exception {
        var etag = PlatformApi.etag(client, companyId);

        var result = PlatformApi.patchSubscription(client, companyId, etag, "{\"status\":\"ACTIVE\"}");

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldReturnNotFoundWhenChangingSubscriptionOfUnknownCompany() throws Exception {
        var unknown = UUID.randomUUID();

        var patch = PlatformApi.patchSubscription(client, unknown, "\"0\"", ACTIVATE);
        var history = client.get(PlatformApi.COMPANIES + "/" + unknown + "/subscription-history");

        assertThat(patch.getResponse().getStatus()).isEqualTo(404);
        assertThat(history.getResponse().getStatus()).isEqualTo(404);
    }
}
