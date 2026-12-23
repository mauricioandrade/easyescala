package br.com.easyescala.company.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EstablishmentControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldCreateEstablishmentWithNormalizedStateWhenDataIsValid() throws Exception {
        var response = StructureApi.createEstablishment(admin, "Filial Centro");

        assertThat(response.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<String>read(response, "$.state")).isEqualTo("PE");
        assertThat(Json.<Boolean>read(response, "$.archived")).isFalse();
    }

    @Test
    void shouldRejectEstablishmentNameThatDiffersOnlyInCase() throws Exception {
        StructureApi.createEstablishment(admin, "Filial Centro");

        var duplicate = StructureApi.createEstablishment(admin, "filial centro");

        assertThat(duplicate.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(duplicate, "$.type")).endsWith("/establishment-name-taken");
    }

    @Test
    void shouldRejectStateThatIsNotTwoLetters() throws Exception {
        var response = admin.post("/api/v1/establishments", "{\"name\":\"X\",\"state\":\"PER\",\"city\":\"Recife\"}");

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldUpdateEstablishmentWhenNameIsFree() throws Exception {
        var id = StructureApi.establishmentId(admin, "Filial Centro");

        var response = admin.put("/api/v1/establishments/" + id,
                "{\"name\":\"Filial Sul\",\"state\":\"SP\",\"city\":\"Santos\"}");

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(response, "$.name")).isEqualTo("Filial Sul");
        assertThat(Json.<String>read(response, "$.city")).isEqualTo("Santos");
    }

    @Test
    void shouldListActiveEstablishmentsWithTheirDepartments() throws Exception {
        var id = StructureApi.establishmentId(admin, "Filial Centro");
        StructureApi.createDepartment(admin, id, "Caixa");

        var list = admin.get("/api/v1/establishments");

        assertThat(Json.<List<String>>read(list, "$.content[*].name")).containsExactly("Filial Centro", "Principal");
        assertThat(Json.<List<String>>read(list, "$.content[0].departments[*].name")).containsExactly("Caixa");
    }
}
