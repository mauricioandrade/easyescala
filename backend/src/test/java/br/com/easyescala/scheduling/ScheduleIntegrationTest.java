package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.PatternApi;
import br.com.easyescala.support.PatternApi.Assignment;
import br.com.easyescala.support.ShiftApi;
import br.com.easyescala.support.StructureApi;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

/**
 * A company with the Pista department and the M (05:00-13:00) and T (13:00-21:00) shifts, seen on 2027-01-02.
 */
abstract class ScheduleIntegrationTest extends ApiIntegrationTest {

    protected static final LocalDate TODAY = LocalDate.parse("2027-01-02");
    protected static final String FEBRUARY = "2027-02";
    private static final Instant NOW = Instant.parse("2027-01-02T15:00:00Z");
    private static final String AFTERNOON = """
            {"code":"T","name":"Tarde","start":"13:00","end":"21:00","breakMinutes":60,"breakSlots":["15:00"]}
            """;

    @Autowired
    protected IdentityFixture identity;
    protected IdentityFixture.CompanyAdmin owner;
    protected ApiClient admin;
    protected UUID establishment;
    protected UUID pista;
    protected String morning;
    protected String afternoon;

    @BeforeEach
    void createCompany() throws Exception {
        clock.advance(Duration.between(clock.instant(), NOW));
        owner = identity.companyAdmin();
        admin = client(owner.email());
        establishment = StructureApi.defaultEstablishmentId(admin);
        pista = StructureApi.departmentId(admin, establishment, "Pista");
        morning = Json.read(ShiftApi.create(admin, ShiftApi.MORNING), "$.id");
        afternoon = Json.read(ShiftApi.create(admin, AFTERNOON), "$.id");
    }

    protected ApiClient client(String email) throws Exception {
        var client = newClient();
        client.login(email, IdentityFixture.PASSWORD);
        return client;
    }

    protected UUID employee(String name, LocalDate admission) throws Exception {
        return EmployeeApi.createId(admin, NewEmployeeJson.valid(pista).withName(name).withAdmission(admission));
    }

    /**
     * Assigns, from the date on, a cycle with one M, T or - (rest) per day.
     */
    protected void assign(UUID employeeId, LocalDate from, String cycle) throws Exception {
        var shifts = cycle.chars().mapToObj(day -> day == 'M' ? morning : day == 'T' ? afternoon : null)
                .toArray(String[]::new);
        var pattern = PatternApi.createId(admin, "Ciclo " + UUID.randomUUID(), shifts);
        PatternApi.assign(admin, employeeId, Assignment.from(pattern, from));
    }

    protected ApiClient managerOf(UUID departmentId) throws Exception {
        var email = IdentityFixture.uniqueEmail();
        identity.grant(owner.companyId(), identity.member(email).getId(), Role.MANAGER);
        var memberId = Json.<List<String>>read(admin.get("/api/v1/members?role=MANAGER"), "$.content[*].id").getFirst();
        admin.put("/api/v1/members/" + memberId + "/departments",
                "{\"departmentIds\":[\"%s\"]}".formatted(departmentId));
        return client(email);
    }

    protected static void assertProblem(MvcResult result, int status, String type) {
        assertThat(result.getResponse().getStatus()).isEqualTo(status);
        assertThat(Json.<String>read(result, "$.type")).endsWith(type);
    }
}
