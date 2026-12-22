package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.IntegrationTest;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class WorkforceRlsIT extends IntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldHideWorkforceRowsOfAnotherCompany() {
        var adminA = identity.companyAdmin();
        var companyB = identity.companyAdmin().companyId();
        var employeeOfB = TenantContext.runAsSystem(() -> insertEmployee(companyB));
        TenantContext.set(AccessScope.companyAdmin(adminA.userId(), adminA.companyId()));

        var employees = count("SELECT count(*) FROM employees WHERE id = ?", employeeOfB);
        var employments = count("SELECT count(*) FROM employments WHERE employee_id = ?", employeeOfB);

        assertThat(employees).isZero();
        assertThat(employments).isZero();
    }

    private UUID insertEmployee(UUID companyId) {
        var id = UUID.randomUUID();
        var now = Timestamp.from(Instant.now());
        jdbcClient.sql("INSERT INTO employees (id, company_id, name, cpf, job_title, weekly_contract_minutes, "
                        + "created_at, updated_at) VALUES (?, ?, 'Ana', '52998224725', 'Frentista', 2520, ?, ?)")
                .params(id, companyId, now, now).update();
        jdbcClient.sql("INSERT INTO employments (id, company_id, employee_id, admission_date, admitted_at) "
                        + "VALUES (?, ?, ?, ?, ?)")
                .params(UUID.randomUUID(), companyId, id, LocalDate.now(), now).update();
        return id;
    }

    private long count(String sql, UUID param) {
        return jdbcClient.sql(sql).param(param).query(Long.class).single();
    }
}
