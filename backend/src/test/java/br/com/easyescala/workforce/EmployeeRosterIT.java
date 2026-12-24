package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import br.com.easyescala.support.WorkforceSql.Posting;
import br.com.easyescala.workforce.EmployeeRoster.Period;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class EmployeeRosterIT extends ApiIntegrationTest {

    private static final Period FEBRUARY = new Period(LocalDate.parse("2027-02-01"), LocalDate.parse("2027-02-28"));

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private EmployeeRoster roster;
    @Autowired
    private JdbcClient jdbcClient;
    private WorkforceSql sql;
    private ApiClient client;
    private UUID companyId;
    private UUID pista;
    private UUID caixa;
    private AccessScope adminScope;

    @BeforeEach
    void setUp() throws Exception {
        var admin = identity.companyAdmin();
        companyId = admin.companyId();
        sql = new WorkforceSql(jdbcClient);
        client = newClient();
        client.login(admin.email(), IdentityFixture.PASSWORD);
        var principal = StructureApi.defaultEstablishmentId(client);
        pista = StructureApi.departmentId(client, principal, "Pista");
        caixa = StructureApi.departmentId(client, principal, "Caixa");
        adminScope = AccessScope.companyAdmin(admin.userId(), companyId);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldListDaysFromAdmissionAndUntilDismissalWhenEmploymentChangesInTheMonth() throws Exception {
        sql.dismiss(employee("Bruno", pista), LocalDate.parse("2027-02-15"), null);
        sql.dismiss(employee("Ana", pista), LocalDate.parse("2026-01-01"), LocalDate.parse("2027-02-20"));

        var entries = rosterOf(pista);

        assertThat(entries).extracting(RosterEntry::name).containsExactly("Ana", "Bruno");
        assertThat(entries.get(0).days()).hasSize(20).endsWith(LocalDate.parse("2027-02-20"));
        assertThat(entries.get(1).days()).hasSize(14).startsWith(LocalDate.parse("2027-02-15"));
    }

    @Test
    void shouldSplitDaysBetweenDepartmentsWhenEmployeeIsTransferredInTheMonth() throws Exception {
        var id = employee("Carla", pista);
        sql.dismiss(id, LocalDate.parse("2026-01-01"), null);
        sql.addPosting(companyId, id, new Posting(caixa, LocalDate.parse("2027-02-10")));

        var inPista = rosterOf(pista).getFirst().days();
        var inCaixa = rosterOf(caixa).getFirst().days();

        assertThat(inPista).hasSize(9).endsWith(LocalDate.parse("2027-02-09"));
        assertThat(inCaixa).hasSize(19).startsWith(LocalDate.parse("2027-02-10"));
    }

    @Test
    void shouldReturnEmptyRosterWhenDepartmentHasNoEmployees() {
        var entries = rosterOf(caixa);

        assertThat(entries).isEmpty();
    }

    private List<RosterEntry> rosterOf(UUID departmentId) {
        TenantContext.set(adminScope);
        return roster.forDepartment(adminScope, departmentId, FEBRUARY);
    }

    private UUID employee(String name, UUID departmentId) throws Exception {
        return EmployeeApi.createId(client, NewEmployeeJson.valid(departmentId).withName(name));
    }
}
