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
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class PatternAssignmentRulesIT extends ApiIntegrationTest {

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
    void shouldRefusePastStartPositionOutsideCycleAndArchivedPattern() throws Exception {
        var past = assign(Assignment.from(pattern, today.minusDays(1)));
        var outside = assign(new Assignment(pattern, today, "[{\"position\":3,\"shiftId\":null}]"));
        admin.post(PatternApi.BASE_PATH + "/" + pattern + "/archive", "");
        var archived = assign(Assignment.from(pattern, today));

        assertRefused(past, "/valid-from-in-past");
        assertRefused(outside, "/position-out-of-range");
        assertRefused(archived, "/pattern-archived");
    }

    @Test
    void shouldLockLengthButNotContentOfPatternInUse() throws Exception {
        assign(Assignment.from(pattern, today));
        var headers = new HttpHeaders();
        headers.setIfMatch("\"0\"");
        var path = PatternApi.BASE_PATH + "/" + pattern;

        var longer = admin.put(path, PatternApi.json("Frentistas", morning, morning, null, null), headers);
        var sameLength = admin.put(path, PatternApi.json("Frentistas", morning, null, null), headers);

        assertRefused(longer, "/pattern-length-locked");
        assertThat(sameLength.getResponse().getStatus()).isEqualTo(200);
    }

    private MvcResult assign(Assignment assignment) throws Exception {
        return PatternApi.assign(admin, employee, assignment);
    }

    private static void assertRefused(MvcResult result, String type) {
        assertThat(result.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(result, "$.type")).endsWith(type);
    }
}
