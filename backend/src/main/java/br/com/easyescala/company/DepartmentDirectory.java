package br.com.easyescala.company;

import br.com.easyescala.company.data.DepartmentRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read access to active departments (and their establishment) for other modules.
 */
@Service
@Transactional(readOnly = true)
public class DepartmentDirectory {

    private final DepartmentRepository departments;

    DepartmentDirectory(DepartmentRepository departments) {
        this.departments = departments;
    }

    public Optional<DepartmentView> findActive(UUID companyId, UUID departmentId) {
        return listActiveIn(companyId, Set.of(departmentId)).stream().findFirst();
    }

    public List<DepartmentView> listActive(UUID companyId) {
        return departments.findActiveViews(companyId);
    }

    public List<DepartmentView> listActiveIn(UUID companyId, Collection<UUID> departmentIds) {
        if (departmentIds.isEmpty()) {
            return List.of();
        }
        return departments.findActiveViewsIn(companyId, departmentIds);
    }

    public List<DepartmentView> findAnyIn(UUID companyId, Collection<UUID> departmentIds) {
        if (departmentIds.isEmpty()) {
            return List.of();
        }
        return departments.findViewsIn(companyId, departmentIds);
    }
}
