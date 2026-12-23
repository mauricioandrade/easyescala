package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IntegrationTest;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class DepartmentDirectoryIsolationIT extends IntegrationTest {

    @Autowired
    private CompanyService companyService;
    @Autowired
    private DepartmentDirectory directory;

    @Test
    void shouldNotSeeDepartmentOfAnotherCompany() {
        var companyA = CompanyFixture.create(companyService);
        var companyB = CompanyFixture.create(companyService);
        var departmentOfB = asAdminOf(companyB.id(), () -> directory.listActive(companyB.id())).getFirst().id();

        var found = asAdminOf(companyA.id(), () -> directory.listActiveIn(companyB.id(), List.of(departmentOfB)));

        assertThat(found).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenNoIdsAreGiven() {
        var company = CompanyFixture.create(companyService);

        var found = asAdminOf(company.id(), () -> directory.listActiveIn(company.id(), List.of()));

        assertThat(found).isEmpty();
    }

    private static <T> T asAdminOf(UUID companyId, Supplier<T> work) {
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), companyId));
        try {
            return work.get();
        } finally {
            TenantContext.clear();
        }
    }
}
