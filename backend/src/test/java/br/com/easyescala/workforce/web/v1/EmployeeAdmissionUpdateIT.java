package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import br.com.easyescala.support.WorkforceSql.Posting;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeAdmissionUpdateIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private IdentityFixture.CompanyAdmin adminAccount;
    private ApiClient admin;
    private NewEmployeeJson original;
    private UUID id;

    @BeforeEach
    void setUp() throws Exception {
        adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        var pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
        original = NewEmployeeJson.valid(pista);
        id = EmployeeApi.createId(admin, original);
    }

    @Test
    void shouldMoveAdmissionWithFirstAssignmentAndChangeEtag() throws Exception {
        var future = LocalDate.now().plusDays(10);

        var response = EmployeeApi.update(admin, id, original.withAdmission(future), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(response.getResponse().getHeader("ETag")).isNotEqualTo(FIRST_ETAG);
        assertThat(Json.<String>read(response, "$.status")).isEqualTo("FUTURE_ADMISSION");
        assertThat(Json.<List<String>>read(response, "$.history.assignments[*].startDate"))
                .containsExactly(future.toString());
    }

    @Test
    void shouldAuditChangedFieldNamesWithoutValues() throws Exception {
        EmployeeApi.update(admin, id, original.withName("Ana Souza Lima"), FIRST_ETAG);

        var payload = TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT payload::text FROM audit_events WHERE target_id = ? AND type = 'employee.updated'")
                .param(id).query(String.class).single());

        assertThat(payload).contains("\"name\"").doesNotContain("Ana Souza Lima");
    }

    @Test
    void shouldRejectAdmissionAfterDismissal() throws Exception {
        new WorkforceSql(jdbcClient).dismiss(id, LocalDate.now().minusYears(1), LocalDate.now().minusDays(1));

        var response = EmployeeApi.update(admin, id, original.withAdmission(LocalDate.now()), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/invalid-admission-date");
    }

    @Test
    void shouldRejectAdmissionOnOrAfterTransfer() throws Exception {
        var caixa = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Norte"), "Caixa");
        var transfer = LocalDate.now().plusDays(5);
        new WorkforceSql(jdbcClient).addPosting(adminAccount.companyId(), id, new Posting(caixa, transfer));

        var response = EmployeeApi.update(admin, id, original.withAdmission(transfer), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/invalid-admission-date");
    }
}
