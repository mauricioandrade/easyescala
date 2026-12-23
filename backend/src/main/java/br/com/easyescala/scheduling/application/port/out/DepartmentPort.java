package br.com.easyescala.scheduling.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentPort {

    /**
     * The establishment of the department, if the department is active in the company.
     */
    Optional<UUID> findEstablishmentOf(UUID companyId, UUID departmentId);
}
