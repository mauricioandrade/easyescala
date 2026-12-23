package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeListIT extends ApiIntegrationTest {

    private static final String LIST = "/api/v1/employees";
    private static final String NAMES = "$.content[*].name";
    private static final int BULK_SIZE = 1_000;
    private static final Duration REASONABLE_LIST_TIME = Duration.ofSeconds(2);

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private IdentityFixture.CompanyAdmin adminAccount;
    private ApiClient admin;
    private UUID pista;

    @BeforeEach
    void setUp() throws Exception {
        adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
    }

    @Test
    void shouldPaginateSortedByName() throws Exception {
        create("Carla Reis", pista);
        create("Ana Souza", pista);
        create("Bruno Lima", pista);

        var second = admin.get(LIST + "?page=1&size=2");
        var descending = admin.get(LIST + "?size=2&sort=name,desc");

        assertThat(Json.<List<String>>read(second, NAMES)).containsExactly("Carla Reis");
        assertThat(Json.<Integer>read(second, "$.totalElements")).isEqualTo(3);
        assertThat(Json.<Integer>read(second, "$.totalPages")).isEqualTo(2);
        assertThat(Json.<List<String>>read(descending, NAMES)).containsExactly("Carla Reis", "Bruno Lima");
    }

    @Test
    void shouldRejectSortByUnknownField() throws Exception {
        var response = admin.get(LIST + "?sort=cpf,asc");

        assertThat(response.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void shouldListThousandEmployeesInReasonableTime() throws Exception {
        new WorkforceSql(jdbcClient).insertEmployees(adminAccount.companyId(), pista, BULK_SIZE);
        var start = System.nanoTime();

        var response = admin.get(LIST + "?size=100&q=bulk");

        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(REASONABLE_LIST_TIME);
        assertThat(Json.<Integer>read(response, "$.totalElements")).isEqualTo(BULK_SIZE);
        assertThat(Json.<List<String>>read(response, NAMES)).hasSize(100);
    }

    @Test
    void shouldShowDismissedEmployeeOnlyWithDismissedFilter() throws Exception {
        var dismissed = create("Bruno Lima", pista);
        create("Ana Souza", pista);
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withName("Carla Reis")
                .withAdmission(LocalDate.now().plusDays(5)));
        new WorkforceSql(jdbcClient).dismiss(dismissed, LocalDate.now().minusYears(1), LocalDate.now().minusDays(1));

        var current = admin.get(LIST);
        var dismissedList = admin.get(LIST + "?status=DISMISSED");

        assertThat(Json.<List<String>>read(current, NAMES)).containsExactly("Ana Souza", "Carla Reis");
        assertThat(Json.<List<String>>read(dismissedList, NAMES)).containsExactly("Bruno Lima");
        assertThat(Json.<String>read(dismissedList, "$.content[0].status")).isEqualTo("DISMISSED");
    }

    private UUID create(String name, UUID departmentId) throws Exception {
        return EmployeeApi.createId(admin, NewEmployeeJson.valid(departmentId).withName(name));
    }
}
