package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.BillingTestSupport;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeLimitIT extends ApiIntegrationTest {

    private static final String FIRST_ETAG = "\"0\"";

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private SubscriptionService subscriptions;

    private UUID companyId;
    private ApiClient admin;
    private UUID department;

    @BeforeEach
    void setUp() throws Exception {
        var account = identity.companyAdmin();
        companyId = account.companyId();
        BillingTestSupport.startTrial(subscriptions, companyId, 30);
        BillingTestSupport.changeLimit(subscriptions, companyId, 2);
        admin = newClient();
        admin.login(account.email(), IdentityFixture.PASSWORD);
        department = StructureApi.defaultDepartmentId(admin);
    }

    @Test
    void shouldBlockNewEmployeeWhenLimitIsReached() throws Exception {
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));

        var response = EmployeeApi.create(admin, NewEmployeeJson.valid(department));

        assertThat(response.getResponse().getStatus()).isEqualTo(422);
        assertThat(Json.<String>read(response, "$.type")).endsWith("/employee-limit-reached");
        assertThat(Json.<String>read(response, "$.detail")).contains("permite 2 funcionários");
    }

    @Test
    void shouldAcceptFutureAdmissionWhileThereIsRoom() throws Exception {
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));

        var response = EmployeeApi.create(admin,
                NewEmployeeJson.valid(department).withAdmission(LocalDate.now().plusDays(10)));

        assertThat(response.getResponse().getStatus()).isEqualTo(201);
    }

    @Test
    void shouldKeepEditingWhenCompanyIsAboveReducedLimit() throws Exception {
        var original = NewEmployeeJson.valid(department);
        var id = EmployeeApi.createId(admin, original);
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));
        BillingTestSupport.changeLimit(subscriptions, companyId, 1);

        var response = EmployeeApi.update(admin, id, original.withName("Ana Lima"), FIRST_ETAG);

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void shouldBlockMovingAdmissionEarlierWhenLimitIsReached() throws Exception {
        EmployeeApi.create(admin, NewEmployeeJson.valid(department));
        var future = NewEmployeeJson.valid(department).withAdmission(LocalDate.now().plusDays(10));
        var id = EmployeeApi.createId(admin, future);
        BillingTestSupport.changeLimit(subscriptions, companyId, 1);

        var earlier = EmployeeApi.update(admin, id, future.withAdmission(LocalDate.now().plusDays(5)), FIRST_ETAG);
        var later = EmployeeApi.update(admin, id, future.withAdmission(LocalDate.now().plusDays(15)), FIRST_ETAG);

        assertThat(earlier.getResponse().getStatus()).isEqualTo(422);
        assertThat(later.getResponse().getStatus()).isEqualTo(200);
    }
}
