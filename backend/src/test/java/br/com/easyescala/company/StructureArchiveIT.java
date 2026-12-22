package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class StructureArchiveIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @MockitoBean
    private DepartmentUsage usage;

    private ApiClient admin;

    @BeforeEach
    void setUp() throws Exception {
        given(usage.countBlockingEmployees(any())).willReturn(0L);
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldRefuseArchivingLastActiveDepartment() throws Exception {
        var department = StructureApi.defaultDepartmentId(admin);

        var response = admin.post("/api/v1/departments/" + department + "/archive", "");

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/last-active-department");
    }

    @Test
    void shouldRefuseArchivingLastActiveEstablishment() throws Exception {
        var establishment = StructureApi.defaultEstablishmentId(admin);

        var response = admin.post("/api/v1/establishments/" + establishment + "/archive", "");

        assertThat(Json.<String>read(response, "$.type")).endsWith("/last-active-establishment");
    }

    @Test
    void shouldReportBlockingEmployeesWhenArchivingDepartment() throws Exception {
        var caixa = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Caixa");
        given(usage.countBlockingEmployees(eq(caixa))).willReturn(2L);

        var response = admin.post("/api/v1/departments/" + caixa + "/archive", "");

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.detail")).contains("há 2 funcionários ativos");
    }

    @Test
    void shouldArchiveDepartmentsTogetherWithEstablishment() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        StructureApi.createDepartment(admin, centro, "Caixa");

        var response = admin.post("/api/v1/establishments/" + centro + "/archive", "");

        assertThat(Json.<Boolean>read(response, "$.archived")).isTrue();
        assertThat(Json.<List<Boolean>>read(response, "$.departments[*].archived")).containsExactly(true);
        assertThat(Json.<List<String>>read(admin.get("/api/v1/departments"), "$[*].name")).containsExactly("Geral");
    }

    @Test
    void shouldKeepDepartmentsArchivedWhenEstablishmentIsReactivated() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        var caixa = StructureApi.departmentId(admin, centro, "Caixa");
        admin.post("/api/v1/establishments/" + centro + "/archive", "");

        var reactivated = admin.post("/api/v1/establishments/" + centro + "/reactivate", "");
        var department = admin.post("/api/v1/departments/" + caixa + "/reactivate", "");

        assertThat(Json.<List<Boolean>>read(reactivated, "$.departments[*].archived")).containsExactly(true);
        assertThat(Json.<Boolean>read(department, "$.archived")).isFalse();
    }

    @Test
    void shouldListArchivedEstablishmentsOnlyWhenFilteringByArchived() throws Exception {
        var centro = StructureApi.establishmentId(admin, "Centro");
        admin.post("/api/v1/establishments/" + centro + "/archive", "");

        var archived = admin.get("/api/v1/establishments?status=ARCHIVED");

        assertThat(Json.<List<String>>read(archived, "$.content[*].name")).containsExactly("Centro");
    }
}
