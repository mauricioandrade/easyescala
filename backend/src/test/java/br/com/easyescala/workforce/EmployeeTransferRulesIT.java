package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MvcResult;

class EmployeeTransferRulesIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private ApiClient admin;
    private UUID pista;
    private UUID caixa;
    private UUID id;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, centro, "Caixa");
        id = EmployeeApi.createId(admin, pista);
    }

    @Test
    void shouldRejectStartDateInThePast() throws Exception {
        assertRule(EmployeeApi.transfer(admin, id, caixa, LocalDate.now().minusDays(1), FIRST_ETAG),
                "transfer-date-in-past");
    }

    @Test
    void shouldRejectSecondPendingTransfer() throws Exception {
        var first = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(3), FIRST_ETAG);
        var etag = first.getResponse().getHeader("ETag");

        assertRule(EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(5), etag), "transfer-pending");
    }

    @Test
    void shouldRejectTransferToSameDepartment() throws Exception {
        assertRule(EmployeeApi.transfer(admin, id, pista, LocalDate.now().plusDays(1), FIRST_ETAG), "same-department");
    }

    @Test
    void shouldRejectTransferOfDismissedEmployee() throws Exception {
        new WorkforceSql(jdbcClient).dismiss(id, LocalDate.now().minusYears(1), LocalDate.now().minusDays(1));

        assertRule(EmployeeApi.transfer(admin, id, caixa, LocalDate.now(), FIRST_ETAG), "employee-dismissed");
    }

    @Test
    void shouldRequireCurrentEtag() throws Exception {
        var missing = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(1), null);
        var stale = EmployeeApi.transfer(admin, id, caixa, LocalDate.now().plusDays(1), "\"7\"");

        assertThat(missing.getResponse().getStatus()).isEqualTo(428);
        assertThat(stale.getResponse().getStatus()).isEqualTo(412);
    }

    private static void assertRule(MvcResult response, String type) throws Exception {
        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/" + type);
    }
}
