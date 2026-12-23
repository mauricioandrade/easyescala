package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.workforce.EmployeeRoster.Period;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeRosterScopeIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private EmployeeRoster roster;
    private UUID companyId;
    private UUID pista;
    private UUID caixa;
    private UUID employeeInPista;

    @BeforeEach
    void setUp() throws Exception {
        var admin = identity.companyAdmin();
        companyId = admin.companyId();
        ApiClient client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);
        var principal = StructureApi.defaultEstablishmentId(client);
        pista = StructureApi.departmentId(client, principal, "Pista");
        caixa = StructureApi.departmentId(client, principal, "Caixa");
        employeeInPista = EmployeeApi.createId(client, pista);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldFindEmployeeOnlyWhenManagerScopeCoversTheirDepartment() {
        var hidden = roster.findWritable(managerOf(caixa), employeeInPista);
        var found = roster.findWritable(managerOf(pista), employeeInPista);

        assertThat(hidden).isEmpty();
        assertThat(found).hasValueSatisfying(employee -> assertThat(employee.currentDepartmentId()).isEqualTo(pista));
    }

    @Test
    void shouldTreatDepartmentOutsideManagerScopeAsMissing() {
        var today = LocalDate.now();
        var period = new Period(today, today.plusDays(6));
        var scope = managerOf(caixa);

        assertThatThrownBy(() -> roster.forDepartment(scope, pista, period)).isInstanceOf(NotFoundException.class);
    }

    private AccessScope managerOf(UUID departmentId) {
        var scope = AccessScope.manager(UUID.randomUUID(), companyId, Set.of(departmentId));
        TenantContext.set(scope);
        return scope;
    }
}
