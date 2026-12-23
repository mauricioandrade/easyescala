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

class DepartmentControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldAcceptSameDepartmentNameInDifferentEstablishments() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        var sul = StructureApi.establishmentId(admin, "Sul");
        StructureApi.createDepartment(admin, centro, "Pista");

        var sameEstablishment = StructureApi.createDepartment(admin, centro, "PISTA");
        var otherEstablishment = StructureApi.createDepartment(admin, sul, "Pista");

        assertThat(sameEstablishment.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(sameEstablishment, "$.type")).endsWith("/department-name-taken");
        assertThat(otherEstablishment.getResponse().getStatus()).isEqualTo(201);
    }

    @Test
    void shouldRenameDepartment() throws Exception {
        var id = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");

        var response = admin.put("/api/v1/departments/" + id, "{\"name\":\"Pista 24h\"}");

        assertThat(Json.<String>read(response, "$.name")).isEqualTo("Pista 24h");
    }

    @Test
    void shouldRefuseDepartmentInArchivedEstablishment() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        admin.post("/api/v1/establishments/" + centro + "/archive", "");

        var response = StructureApi.createDepartment(admin, centro, "Caixa");

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/establishment-archived");
    }

    @Test
    void shouldListActiveDepartmentOptionsWithEstablishmentName() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        StructureApi.createDepartment(admin, centro, "Caixa");

        var options = admin.get("/api/v1/departments");

        assertThat(Json.<List<String>>read(options, "$[*].name")).containsExactly("Caixa", "Geral");
        assertThat(Json.<List<String>>read(options, "$[*].establishmentName")).containsExactly("Centro", "Principal");
    }
}
