package br.com.easyescala.support;

import br.com.easyescala.shared.tenant.TenantContext;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public final class WorkforceSql {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private final JdbcClient jdbcClient;

    public WorkforceSql(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void dismiss(UUID employeeId, LocalDate admission, LocalDate dismissal) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("UPDATE employments SET admission_date = ?, dismissal_date = ? WHERE employee_id = ?")
                    .params(admission, dismissal, employeeId).update();
            jdbcClient.sql("UPDATE department_assignments SET start_date = ? WHERE employee_id = ?")
                    .params(admission, employeeId).update();
        });
    }

    public void addPosting(UUID companyId, UUID employeeId, Posting posting) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("INSERT INTO department_assignments "
                        + "(id, company_id, employee_id, department_id, start_date, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")
                .params(UUID.randomUUID(), companyId, employeeId, posting.departmentId(), posting.startDate(),
                        Timestamp.from(Instant.now()))
                .update();
        });
    }

    public void insertEmployees(UUID companyId, UUID departmentId, int count) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("""
                WITH new_employees AS (
                    INSERT INTO employees (id, company_id, name, cpf, job_title, weekly_contract_minutes,
                                           created_at, updated_at)
                    SELECT gen_random_uuid(), :company, 'Bulk ' || n, lpad(n::text, 11, '0'), 'Frentista', 2520,
                           now(), now()
                    FROM generate_series(1, :count) AS n
                    RETURNING id),
                new_employments AS (
                    INSERT INTO employments (id, company_id, employee_id, admission_date, admitted_at)
                    SELECT gen_random_uuid(), :company, id, CAST(:today AS date), now() FROM new_employees)
                INSERT INTO department_assignments (id, company_id, employee_id, department_id, start_date, created_at)
                SELECT gen_random_uuid(), :company, id, :department, CAST(:today AS date), now() FROM new_employees
                """).param("company", companyId).param("department", departmentId).param("count", count)
                .param("today", LocalDate.now(SAO_PAULO)).update();
        });
    }

    public void dismissSome(UUID companyId, int count) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("""
                    UPDATE employments SET admission_date = CAST(:today AS date) - 30,
                                           dismissal_date = CAST(:today AS date) - 1
                    WHERE employee_id IN (SELECT id FROM employees WHERE company_id = :company ORDER BY id LIMIT :count)
                    """).param("company", companyId).param("count", count)
                    .param("today", LocalDate.now(SAO_PAULO)).update();
        });
    }

    public UUID anyDepartmentOf(UUID companyId) {
        return TenantContext.runAsSystem(() -> jdbcClient.sql("SELECT id FROM departments WHERE company_id = ? LIMIT 1")
                .param(companyId).query(UUID.class).single());
    }

    public void linkUser(UUID employeeId, UUID userId) {
        TenantContext.runAsSystem(() -> {
            jdbcClient.sql("UPDATE employees SET user_id = ? WHERE id = ?").params(userId, employeeId).update();
        });
    }

    public String membershipStatus(UUID companyId, UUID userId) {
        return TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT status FROM memberships WHERE company_id = ? AND user_id = ?")
                .params(companyId, userId).query(String.class).single());
    }

    public String membershipRole(UUID companyId, UUID userId) {
        return TenantContext.runAsSystem(() -> jdbcClient
                .sql("SELECT role FROM memberships WHERE company_id = ? AND user_id = ?")
                .params(companyId, userId).query(String.class).single());
    }

    public record Posting(UUID departmentId, LocalDate startDate) {
    }
}
