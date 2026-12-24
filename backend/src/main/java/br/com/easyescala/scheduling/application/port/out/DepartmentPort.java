package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.DepartmentRef;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentPort {

    /**
     * The department, if it is active in the company.
     */
    Optional<DepartmentRef> findActive(UUID companyId, UUID departmentId);

    /**
     * The establishment of each department, archived ones included.
     */
    Map<UUID, UUID> establishmentsOf(UUID companyId, Collection<UUID> departmentIds);
}
