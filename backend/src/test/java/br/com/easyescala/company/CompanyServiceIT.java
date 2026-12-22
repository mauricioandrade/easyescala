package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CnpjFixture;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class CompanyServiceIT extends IntegrationTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldCreateCompanyWithExactlyOneDefaultEstablishmentAndDepartment() {
        var company = CompanyFixture.create(companyService);

        var establishments = countAsSystem("SELECT count(*) FROM establishments WHERE company_id = ? AND is_default", company.id());
        var departments = countAsSystem("SELECT count(*) FROM departments WHERE company_id = ? AND is_default", company.id());

        assertThat(establishments).isEqualTo(1);
        assertThat(departments).isEqualTo(1);
        assertThat(company.state()).isEqualTo("PE");
    }

    @Test
    void shouldCopyCompanyLocationToDefaultEstablishment() {
        var company = CompanyFixture.create(companyService);

        var location = TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT state || '/' || city FROM establishments WHERE company_id = ?").param(company.id())
                .query(String.class).single());

        assertThat(location).isEqualTo("PE/Recife");
    }

    @Test
    void shouldStoreNormalizedCnpjWhenInputIsMasked() {
        var cnpj = CnpjFixture.random();
        var masked = cnpj.substring(0, 2) + "." + cnpj.substring(2, 5).toLowerCase() + "." + cnpj.substring(5, 8) + "/"
                + cnpj.substring(8, 12) + "-" + cnpj.substring(12);

        var company = TenantContext.runAsSystem(() -> companyService.create(
                new NewCompany(masked, " Empresa ", " ", "sp", "São Paulo")));

        assertThat(company.cnpj()).isEqualTo(cnpj);
        assertThat(company.legalName()).isEqualTo("Empresa");
        assertThat(company.tradeName()).isNull();
    }

    @Test
    void shouldRejectDuplicatedCnpjWithoutCreatingAnything() {
        var existing = CompanyFixture.create(companyService);
        var duplicate = new NewCompany(existing.cnpj(), "Outra", null, "PE", "Recife");

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> companyService.create(duplicate)))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.type()).isEqualTo("cnpj-already-registered"));

        assertThat(countAsSystem("SELECT count(*) FROM companies WHERE cnpj = ?", existing.cnpj())).isEqualTo(1);
    }

    @Test
    void shouldRejectInvalidCnpj() {
        var invalid = new NewCompany("11222333000182", "Empresa", null, "PE", "Recife");

        assertThatThrownBy(() -> TenantContext.runAsSystem(() -> companyService.create(invalid)))
                .isInstanceOfSatisfying(BusinessException.class, error -> assertThat(error.type()).isEqualTo("invalid-cnpj"));
    }

    @Test
    void shouldRefuseCreationOutsideSystemScope() {
        assertThatThrownBy(() -> companyService.create(CompanyFixture.newCompany()))
                .isInstanceOf(IllegalStateException.class);
    }

    private long countAsSystem(String sql, Object param) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql(sql).param(param).query(Long.class).single());
    }

    @Test
    void shouldReturnEmptyNameWhenCompanyDoesNotExist() {
        var directory = TenantContext.runAsSystem(() -> companyDirectory.findName(UUID.randomUUID()));

        assertThat(directory).isEmpty();
    }

    @Autowired
    private CompanyDirectory companyDirectory;
}
