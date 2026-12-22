package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CpfFixture;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeCreateRulesIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        pista = StructureApi.departmentId(admin, StructureApi.defaultEstablishmentId(admin), "Pista");
    }

    @Test
    void shouldPointToDismissedEmployeeWhenCpfIsReused() throws Exception {
        var cpf = CpfFixture.random();
        var id = Json.<String>read(EmployeeApi.create(admin,
                NewEmployeeJson.valid(pista).withCpf(cpf).withAdmission(LocalDate.now().minusYears(1))), "$.id");
        dismiss(UUID.fromString(id), LocalDate.now().minusDays(1));

        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withCpf(cpf));

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/cpf-belongs-to-dismissed-employee");
        assertThat(Json.<String>read(response, "$.employeeId")).isEqualTo(id);
    }

    @Test
    void shouldTreatArchivedDepartmentAsMissing() throws Exception {
        var caixa = StructureApi.departmentId(admin, StructureApi.defaultEstablishmentId(admin), "Caixa");
        admin.post("/api/v1/departments/" + caixa + "/archive", "");

        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(caixa));

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    private void dismiss(UUID employeeId, LocalDate date) {
        TenantContext.runAsSystem(() -> { jdbcClient.sql(
                        "UPDATE employments SET dismissal_date = ?, dismissed_at = now() WHERE employee_id = ?")
                .params(date, employeeId).update(); });
    }
}
