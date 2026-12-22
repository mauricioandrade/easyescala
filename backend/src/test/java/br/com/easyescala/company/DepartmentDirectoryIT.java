package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;

import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.DepartmentRepository;
import br.com.easyescala.company.data.Establishment;
import br.com.easyescala.company.data.EstablishmentData;
import br.com.easyescala.company.data.EstablishmentRepository;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IntegrationTest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class DepartmentDirectoryIT extends IntegrationTest {

    private static final Instant NOW = Instant.parse("2026-12-21T12:00:00Z");

    @Autowired
    private CompanyService companyService;
    @Autowired
    private DepartmentDirectory directory;
    @Autowired
    private EstablishmentRepository establishments;
    @Autowired
    private DepartmentRepository departments;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldListDefaultDepartmentWithItsEstablishmentWhenCompanyIsNew() {
        var company = CompanyFixture.create(companyService);

        var active = asAdminOf(company.id(), () -> directory.listActive(company.id()));

        assertThat(active).extracting(DepartmentView::name, DepartmentView::establishmentName)
                .containsExactly(tuple("Geral", "Principal"));
    }

    @Test
    void shouldHideArchivedDepartmentWhenLookingForActiveOnes() {
        var company = CompanyFixture.create(companyService);
        var archived = createDepartment(company.id(), "Caixa", true);

        var found = asAdminOf(company.id(), () -> directory.findActive(company.id(), archived.getId()));

        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindActiveDepartmentWhenItBelongsToCompany() {
        var company = CompanyFixture.create(companyService);
        var pista = createDepartment(company.id(), "Pista", false);

        var found = asAdminOf(company.id(), () -> directory.findActive(company.id(), pista.getId()));

        assertThat(found).map(DepartmentView::name).contains("Pista");
    }

    @Test
    void shouldNotSeeDepartmentOfAnotherCompany() {
        var companyA = CompanyFixture.create(companyService);
        var companyB = CompanyFixture.create(companyService);
        var departmentOfB = createDepartment(companyB.id(), "Pista", false);

        var found = asAdminOf(companyA.id(),
                () -> directory.listActiveIn(companyB.id(), List.of(departmentOfB.getId())));

        assertThat(found).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenNoIdsAreGiven() {
        var company = CompanyFixture.create(companyService);

        var found = asAdminOf(company.id(), () -> directory.listActiveIn(company.id(), List.of()));

        assertThat(found).isEmpty();
    }

    private Department createDepartment(UUID companyId, String name, boolean archived) {
        return TenantContext.runAsSystem(() -> {
            var establishment = establishments.save(
                    new Establishment(companyId, new EstablishmentData("Filial " + name, "pe", "Recife"), NOW));
            var department = new Department(establishment, name, NOW);
            if (archived) {
                department.archive(null, NOW);
            }
            return departments.save(department);
        });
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
