package br.com.easyescala.workforce.data;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class DepartmentHeadcountRepository {

    private static final String COUNT_NOT_DISMISSED = "select count(*) "
            + EmployeeSql.WITH_CURRENT_POSTING_AND_LAST_EMPLOYMENT
            + " where " + EmployeeSql.NOT_DISMISSED
            + " and (current_posting.department_id = :department or "
            + EmployeeSql.PENDING_POSTING_IN.formatted(":department") + ")";

    private final EntityManager entityManager;

    DepartmentHeadcountRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public long countNotDismissed(UUID departmentId, LocalDate today) {
        return (Long) entityManager.createNativeQuery(COUNT_NOT_DISMISSED, Long.class)
                .setParameter("department", departmentId)
                .setParameter("today", today)
                .getSingleResult();
    }
}
