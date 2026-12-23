package br.com.easyescala.workforce.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeSearchRepository {

    private static final String FROM = EmployeeSql.WITH_CURRENT_POSTING_AND_LAST_EMPLOYMENT
            + " where e.company_id = :companyId";
    private static final String CURRENT = " and " + EmployeeSql.NOT_DISMISSED;
    private static final String DISMISSED = " and last_employment.dismissal_date < :today";
    private static final String SCOPE = " and (current_posting.department_id in (:scope) or "
            + EmployeeSql.PENDING_POSTING_IN.formatted(":scope") + ")";
    private static final String DEPARTMENT = " and current_posting.department_id in (:departments)";
    private static final String NAME = " and lower(e.name) like :name escape '\\'";
    private static final String CPF = " and e.cpf like :cpf";

    private final EntityManager entityManager;

    EmployeeSearchRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Page<UUID> search(EmployeeSearchCriteria criteria, Pageable pageable) {
        if (criteria.matchesNothing()) {
            return Page.empty(pageable);
        }
        var parameters = new HashMap<String, Object>();
        var where = where(criteria, parameters);
        var direction = criteria.descending() ? "desc" : "asc";
        var select = entityManager.createNativeQuery("select e.id " + where
                + " order by lower(e.name) " + direction + ", e.id", UUID.class);
        bind(select, parameters).setFirstResult((int) pageable.getOffset()).setMaxResults(pageable.getPageSize());
        var count = bind(entityManager.createNativeQuery("select count(*) " + where, Long.class), parameters);
        @SuppressWarnings("unchecked")
        List<UUID> ids = select.getResultList();
        return new PageImpl<>(ids, pageable, (Long) count.getSingleResult());
    }

    private static String where(EmployeeSearchCriteria criteria, Map<String, Object> parameters) {
        var sql = new StringBuilder(FROM).append(criteria.dismissed() ? DISMISSED : CURRENT);
        parameters.put("companyId", criteria.companyId());
        parameters.put("today", criteria.today());
        if (criteria.scopeDepartmentIds() != null) {
            sql.append(SCOPE);
            parameters.put("scope", criteria.scopeDepartmentIds());
        }
        if (criteria.departmentIds() != null) {
            sql.append(DEPARTMENT);
            parameters.put("departments", criteria.departmentIds());
        }
        appendText(criteria.text(), sql, parameters);
        return sql.toString();
    }

    private static void appendText(EmployeeSearchCriteria.TextFilter text, StringBuilder sql,
            Map<String, Object> parameters) {
        if (text.nameLike() != null) {
            sql.append(NAME);
            parameters.put("name", text.nameLike());
        }
        if (text.cpfLike() != null) {
            sql.append(CPF);
            parameters.put("cpf", text.cpfLike());
        }
    }

    private static Query bind(Query query, Map<String, Object> parameters) {
        parameters.forEach(query::setParameter);
        return query;
    }
}
