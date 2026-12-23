package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.UUID;

/**
 * Minimum coverage of a department: read by the admin and the managers of the department, written by the admin.
 */
public interface ManageCoverageUseCase {

    DepartmentCoverage get(AccessScope scope, UUID departmentId);

    DepartmentCoverage replace(AccessScope scope, CoverageChange change);

    /**
     * The whole new list, accepted only if the stored list still has the expected fingerprint.
     */
    record CoverageChange(long expectedFingerprint, DepartmentCoverage coverage) {
    }
}
