package br.com.easyescala.workforce.data;

import br.com.easyescala.shared.error.BusinessException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeVersions {

    private final EntityManager entityManager;

    EmployeeVersions(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public void requireVersion(Employee employee, long expectedVersion) {
        if (employee.getVersion() != expectedVersion) {
            throw new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version",
                    "Os dados do funcionário mudaram desde que você abriu esta tela. Recarregue e tente de novo.");
        }
    }

    public void increment(Employee employee) {
        entityManager.lock(employee, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
    }
}
