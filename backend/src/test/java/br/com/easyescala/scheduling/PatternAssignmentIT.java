package br.com.easyescala.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.PatternApi;
import br.com.easyescala.support.PatternApi.Assignment;
import br.com.easyescala.support.ShiftApi;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

class PatternAssignmentIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    private ApiClient admin;
    private UUID employee;
    private String morning;
    private String pattern;
    private LocalDate today;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        employee = EmployeeApi.createId(admin, StructureApi.defaultDepartmentId(admin));
        morning = Json.read(ShiftApi.create(admin, ShiftApi.MORNING), "$.id");
        pattern = PatternApi.createId(admin, "Frentistas", morning, morning, null);
        today = LocalDate.now(clock);
    }

    @Test
    void shouldAssignPatternWithOverrides() throws Exception {
        var overrides = "[{\"position\":1,\"shiftId\":null},{\"position\":2,\"shiftId\":\"%s\"}]".formatted(morning);

        var created = assign(new Assignment(pattern, today, overrides));

        var history = admin.get(PatternApi.assignmentsPath(employee));
        assertThat(created.getResponse().getStatus()).isEqualTo(201);
        assertThat(Json.<List<String>>read(history, "$[*].patternName")).containsExactly("Frentistas");
        assertThat(Json.<List<String>>read(history, "$[0].overrides[*].shiftId")).containsExactly(null, morning);
    }

    @Test
    void shouldEndPreviousAssignmentOnTheDayBeforeTheNewOne() throws Exception {
        assign(Assignment.from(pattern, today));

        assign(Assignment.from(pattern, today.plusDays(30)));

        var history = admin.get(PatternApi.assignmentsPath(employee));
        assertThat(Json.<List<String>>read(history, "$[*].validFrom"))
                .containsExactly(today.plusDays(30).toString(), today.toString());
        assertThat(Json.<List<String>>read(history, "$[*].validTo"))
                .containsExactly(null, today.plusDays(29).toString());
    }

    @Test
    void shouldReplaceAssignmentsThatHadNotStarted() throws Exception {
        assign(Assignment.from(pattern, today));
        assign(Assignment.from(pattern, today.plusDays(30)));

        assign(Assignment.from(pattern, today.plusDays(10)));

        var history = admin.get(PatternApi.assignmentsPath(employee));
        assertThat(Json.<List<String>>read(history, "$[*].validFrom"))
                .containsExactly(today.plusDays(10).toString(), today.toString());
        assertThat(Json.<List<String>>read(history, "$[*].validTo"))
                .containsExactly(null, today.plusDays(9).toString());
    }

    private MvcResult assign(Assignment assignment) throws Exception {
        return PatternApi.assign(admin, employee, assignment);
    }
}
