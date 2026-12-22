package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeTransferIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";
    private static final String HISTORY = "$.history.assignments[*].department.name";

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;
    private UUID pista;
    private UUID caixa;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
    }

    @Test
    void shouldKeepCurrentDepartmentUntilTransferStarts() throws Exception {
        var id = employeeAdmitted(LocalDate.now().minusDays(10));

        var created = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(1), FIRST_ETAG);
        clock.advance(Duration.ofDays(1));
        var tomorrow = admin.get("/api/v1/employees/" + id);

        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(created.getResponse().getHeader("ETag")).isNotEqualTo(FIRST_ETAG);
        assertThat(Json.<String>read(created, "$.department.name")).isEqualTo("Pista");
        assertThat(Json.<String>read(created, "$.pendingTransfer.department.name")).isEqualTo("Caixa");
        assertThat(Json.<String>read(tomorrow, "$.department.name")).isEqualTo("Caixa");
        assertThat(Json.<Object>read(tomorrow, "$.pendingTransfer")).isNull();
        assertThat(Json.<List<String>>read(tomorrow, HISTORY)).containsExactly("Pista", "Caixa");
    }

    @Test
    void shouldMoveEmployeeRightAwayWhenTransferStartsToday() throws Exception {
        var id = employeeAdmitted(LocalDate.now().minusDays(10));

        var response = EmployeeApi.transfer(admin, id, caixa, LocalDate.now(), FIRST_ETAG);

        assertThat(Json.<String>read(response, "$.department.name")).isEqualTo("Caixa");
        assertThat(Json.<List<String>>read(response, HISTORY)).containsExactly("Pista", "Caixa");
    }

    @Test
    void shouldReplaceInitialDepartmentWhenTransferStartsOnFutureAdmission() throws Exception {
        var admission = LocalDate.now().plusDays(7);
        var id = employeeAdmitted(admission);

        var response = EmployeeApi.transfer(admin, id, caixa, admission, FIRST_ETAG);

        assertThat(Json.<String>read(response, "$.department.name")).isEqualTo("Caixa");
        assertThat(Json.<List<String>>read(response, HISTORY)).containsExactly("Caixa");
    }

    @Test
    void shouldCancelPendingTransfer() throws Exception {
        var id = employeeAdmitted(LocalDate.now().minusDays(10));
        var created = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(3), FIRST_ETAG);

        var cancelled = EmployeeApi.cancelTransfer(admin, id, created.getResponse().getHeader("ETag"));
        var again = EmployeeApi.cancelTransfer(admin, id, cancelled.getResponse().getHeader("ETag"));

        assertThat(cancelled.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<Object>read(cancelled, "$.pendingTransfer")).isNull();
        assertThat(Json.<List<String>>read(cancelled, HISTORY)).containsExactly("Pista");
        assertThat(again.getResponse().getStatus()).isEqualTo(404);
    }

    private UUID employeeAdmitted(LocalDate admission) throws Exception {
        return EmployeeApi.createId(admin, NewEmployeeJson.valid(pista).withAdmission(admission));
    }
}
