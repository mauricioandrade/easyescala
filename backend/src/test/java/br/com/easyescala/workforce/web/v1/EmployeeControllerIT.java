package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CpfFixture;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeControllerIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
    }

    @Test
    void shouldCreateActiveEmployeeWithLocationAndEtag() throws Exception {
        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(pista));

        assertThat(response.getResponse().getStatus()).isEqualTo(201);
        assertThat(response.getResponse().getHeader("Location")).contains("/api/v1/employees/");
        assertThat(response.getResponse().getHeader("ETag")).isEqualTo("\"0\"");
        assertThat(Json.<String>read(response, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<String>read(response, "$.department.name")).isEqualTo("Pista");
    }

    @Test
    void shouldCreateEmployeeWithFutureAdmission() throws Exception {
        var employee = NewEmployeeJson.valid(pista).withAdmission(LocalDate.now().plusDays(3));

        var response = EmployeeApi.create(admin, employee);

        assertThat(Json.<String>read(response, "$.status")).isEqualTo("FUTURE_ADMISSION");
    }

    @Test
    void shouldRejectInvalidCpf() throws Exception {
        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withCpf("11111111111"));

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
        assertThat(Json.<List<String>>read(response, "$.errors[*].field")).contains("cpf");
    }

    @Test
    void shouldRejectDuplicateCpf() throws Exception {
        var cpf = CpfFixture.random();
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withCpf(cpf));

        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withCpf(cpf));

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/cpf-already-registered");
    }

    @Test
    void shouldRejectEmailOfActiveEmployee() throws Exception {
        var email = IdentityFixture.uniqueEmail();
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withEmail(email));

        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withEmail(email.toUpperCase()));

        assertThat(response.getResponse().getStatus()).isEqualTo(409);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/email-in-use");
    }

    @Test
    void shouldReturnDetailWithEtagHistoryAndContractWarning() throws Exception {
        var id = Json.<String>read(EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withWeeklyHours("44")),
                "$.id");

        var detail = admin.get("/api/v1/employees/" + id);

        assertThat(detail.getResponse().getStatus()).isEqualTo(200);
        assertThat(detail.getResponse().getHeader("ETag")).isEqualTo("\"0\"");
        assertThat(Json.<Number>read(detail, "$.weeklyContractHours").intValue()).isEqualTo(44);
        assertThat(Json.<String>read(detail, "$.warnings[0].code")).isEqualTo("CONTRACT_ABOVE_WEEKLY_LIMIT");
        assertThat(Json.<List<String>>read(detail, "$.history.assignments[*].department.name"))
                .containsExactly("Pista");
        assertThat(Json.<Boolean>read(detail, "$.readOnly")).isFalse();
    }
}
