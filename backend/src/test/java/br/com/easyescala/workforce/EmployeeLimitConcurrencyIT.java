package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.BillingTestSupport;
import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeLimitConcurrencyIT extends ApiIntegrationTest {

    private static final int TIMEOUT_SECONDS = 30;

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private SubscriptionService subscriptions;

    @Test
    void shouldLetOnlyOneOfTwoSimultaneousAdmissionsTakeTheLastSeat() throws Exception {
        var account = identity.companyAdmin();
        BillingTestSupport.startTrial(subscriptions, account.companyId(), 30);
        BillingTestSupport.changeLimit(subscriptions, account.companyId(), 1);
        var first = login(account);
        var second = login(account);
        var department = StructureApi.defaultDepartmentId(first);
        var start = new CountDownLatch(1);

        var statuses = runTogether(start, create(first, department, start), create(second, department, start));

        assertThat(statuses).containsExactlyInAnyOrder(201, 422);
    }

    private ApiClient login(IdentityFixture.CompanyAdmin account) throws Exception {
        var client = newClient();
        client.login(account.email(), IdentityFixture.PASSWORD);
        return client;
    }

    private static Callable<Integer> create(ApiClient client, UUID department, CountDownLatch start) {
        return () -> {
            start.await();
            return EmployeeApi.create(client, NewEmployeeJson.valid(department)).getResponse().getStatus();
        };
    }

    private static List<Integer> runTogether(CountDownLatch start, Callable<Integer> one, Callable<Integer> other)
            throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> futures = List.of(executor.submit(one), executor.submit(other));
            start.countDown();
            return List.of(futures.get(0).get(TIMEOUT_SECONDS, TimeUnit.SECONDS),
                    futures.get(1).get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        }
    }
}
