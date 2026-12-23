package br.com.easyescala.workforce;

import static br.com.easyescala.support.EmploymentApi.etag;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeDismissalIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;

    private ApiClient admin;
    private UUID id;

    @BeforeEach
    void setUp() throws Exception {
        admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var department = StructureApi.defaultDepartmentId(admin);
        var lastYear = LocalDate.now().minusYears(1);
        id = EmployeeApi.createId(admin, NewEmployeeJson.valid(department).withAdmission(lastYear));
    }

    @Test
    void shouldKeepEmployeeActiveUntilTheEndOfTheDismissalDay() throws Exception {
        var today = EmploymentApi.dismiss(admin, id, LocalDate.now(), FIRST_ETAG);
        clock.advance(Duration.ofDays(1));
        var tomorrow = admin.get("/api/v1/employees/" + id);

        assertThat(Json.<String>read(today, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<String>read(today, "$.scheduledDismissalDate")).isEqualTo(LocalDate.now().toString());
        assertThat(Json.<String>read(tomorrow, "$.status")).isEqualTo("DISMISSED");
    }

    @Test
    void shouldCancelFutureDismissal() throws Exception {
        var dismissed = EmploymentApi.dismiss(admin, id, LocalDate.now().plusDays(10), FIRST_ETAG);

        var cancelled = EmploymentApi.cancelDismissal(admin, id, etag(dismissed));
        var again = EmploymentApi.cancelDismissal(admin, id, etag(cancelled));

        assertThat(Json.<String>read(dismissed, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<Object>read(cancelled, "$.scheduledDismissalDate")).isNull();
        assertThat(again.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldRejectDismissalBeforeAdmission() throws Exception {
        var response = EmploymentApi.dismiss(admin, id, LocalDate.now().minusYears(2), FIRST_ETAG);

        assertThat(Json.<String>read(response, "$.type")).endsWith("/dismissal-before-admission");
    }

    @Test
    void shouldRejectSecondDismissal() throws Exception {
        var first = EmploymentApi.dismiss(admin, id, LocalDate.now().plusDays(3), FIRST_ETAG);

        var second = EmploymentApi.dismiss(admin, id, LocalDate.now().plusDays(5), etag(first));

        assertThat(Json.<String>read(second, "$.type")).endsWith("/already-dismissed");
    }

    @Test
    void shouldRefuseCancellingDismissalThatAlreadyHappened() throws Exception {
        var dismissed = EmploymentApi.dismiss(admin, id, LocalDate.now().minusDays(1), FIRST_ETAG);

        var response = EmploymentApi.cancelDismissal(admin, id, etag(dismissed));

        assertThat(Json.<String>read(dismissed, "$.status")).isEqualTo("DISMISSED");
        assertThat(Json.<String>read(response, "$.type")).endsWith("/dismissal-already-effective");
    }
}
