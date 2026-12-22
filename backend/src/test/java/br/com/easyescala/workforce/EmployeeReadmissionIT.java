package br.com.easyescala.workforce;

import static br.com.easyescala.support.EmploymentApi.etag;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.BillingTestSupport;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.EmploymentApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeReadmissionIT extends ApiIntegrationTest {

    private static final LocalDate DISMISSED_ON = LocalDate.now().minusMonths(2);

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private SubscriptionService subscriptions;

    private IdentityFixture.CompanyAdmin account;
    private ApiClient admin;
    private UUID department;
    private UUID id;
    private String etag;

    @BeforeEach
    void setUp() throws Exception {
        account = identity.companyAdmin();
        admin = newClient();
        admin.login(account.email(), IdentityFixture.PASSWORD);
        department = StructureApi.defaultDepartmentId(admin);
        var lastYear = LocalDate.now().minusYears(1);
        id = EmployeeApi.createId(admin, NewEmployeeJson.valid(department).withAdmission(lastYear));
        etag = etag(EmploymentApi.dismiss(admin, id, DISMISSED_ON, "\"0\""));
    }

    @Test
    void shouldReadmitWithNewEmploymentInHistory() throws Exception {
        var response = EmploymentApi.readmit(admin, id, LocalDate.now(), department, etag);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(response, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<List<String>>read(response, "$.history.employments[*].admissionDate")).hasSize(2);
    }

    @Test
    void shouldRejectAdmissionOnOrBeforeLastDismissal() throws Exception {
        var response = EmploymentApi.readmit(admin, id, DISMISSED_ON, department, etag);

        assertThat(Json.<String>read(response, "$.type")).endsWith("/admission-before-last-dismissal");
    }

    @Test
    void shouldRejectReadmissionOfActiveEmployee() throws Exception {
        var active = EmployeeApi.createId(admin, department);

        var response = EmploymentApi.readmit(admin, active, LocalDate.now(), department, "\"0\"");

        assertThat(Json.<String>read(response, "$.type")).endsWith("/employee-not-dismissed");
    }

    @Test
    void shouldRejectReadmissionWhenPlanIsFull() throws Exception {
        BillingTestSupport.startTrial(subscriptions, account.companyId(), 30);
        BillingTestSupport.changeLimit(subscriptions, account.companyId(), 1);
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));

        var response = EmploymentApi.readmit(admin, id, LocalDate.now(), department, etag);

        assertThat(Json.<String>read(response, "$.type")).endsWith("/employee-limit-reached");
    }
}
