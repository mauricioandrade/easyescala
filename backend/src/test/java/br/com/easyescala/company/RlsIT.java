package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IntegrationTest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;

class RlsIT extends IntegrationTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CompanyDirectory companyDirectory;

    @Autowired
    private JdbcClient jdbcClient;

    private CompanySummary companyA;
    private CompanySummary companyB;

    @BeforeEach
    void setUp() {
        companyA = CompanyFixture.create(companyService);
        companyB = CompanyFixture.create(companyService);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldSeeOnlyOwnCompanyRowsWhenScopedToCompanyA() {
        actAsAdminOf(companyA);

        var companies = jdbcClient.sql("SELECT id FROM companies WHERE id IN (?, ?)")
                .params(companyA.id(), companyB.id()).query(UUID.class).list();
        var establishmentsOfB = count("SELECT count(*) FROM establishments WHERE company_id = ?", companyB.id());
        var departmentsOfB = count("SELECT count(*) FROM departments WHERE company_id = ?", companyB.id());

        assertThat(companies).containsExactly(companyA.id());
        assertThat(establishmentsOfB).isZero();
        assertThat(departmentsOfB).isZero();
    }

    @Test
    void shouldSeeNothingWhenThereIsNoTenantContext() {
        var visibleCompanies = count("SELECT count(*) FROM companies WHERE id = ?", companyA.id());

        assertThat(visibleCompanies).isZero();
    }

    @Test
    void shouldRejectInsertIntoAnotherCompany() {
        actAsAdminOf(companyA);

        assertThatThrownBy(() -> jdbcClient.sql(
                        "INSERT INTO establishments (id, company_id, name, state, city, is_default, created_at) "
                                + "VALUES (?, ?, 'X', 'PE', 'Recife', false, ?)")
                .params(UUID.randomUUID(), companyB.id(), Timestamp.from(Instant.now())).update())
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void shouldResolveNameOnlyForOwnCompanyWhenUsingDirectory() {
        actAsAdminOf(companyA);

        var ownName = companyDirectory.findName(companyA.id());
        var otherName = companyDirectory.findName(companyB.id());

        assertThat(ownName).contains("Posto Teste");
        assertThat(otherName).isEmpty();
    }

    private void actAsAdminOf(CompanySummary company) {
        TenantContext.set(AccessScope.companyAdmin(UUID.randomUUID(), company.id()));
    }

    private long count(String sql, UUID param) {
        return jdbcClient.sql(sql).param(param).query(Long.class).single();
    }
}
