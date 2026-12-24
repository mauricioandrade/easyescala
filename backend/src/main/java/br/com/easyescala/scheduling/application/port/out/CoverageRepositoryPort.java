package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import java.util.UUID;

public interface CoverageRepositoryPort {

    DepartmentCoverage find(UUID companyId, UUID departmentId);

    void replace(UUID companyId, DepartmentCoverage coverage);
}
