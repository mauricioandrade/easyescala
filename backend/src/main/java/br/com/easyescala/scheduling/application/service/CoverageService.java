package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ManageCoverageUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.CoverageRepositoryPort;
import br.com.easyescala.scheduling.domain.DepartmentCoverage;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.HashSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class CoverageService implements ManageCoverageUseCase {

    private final CoverageRepositoryPort coverages;
    private final DepartmentAccess departments;
    private final ActiveShifts shifts;
    private final AuditPort audit;

    CoverageService(CoverageRepositoryPort coverages, DepartmentAccess departments, ActiveShifts shifts,
            AuditPort audit) {
        this.coverages = coverages;
        this.departments = departments;
        this.shifts = shifts;
        this.audit = audit;
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentCoverage get(AccessScope scope, UUID departmentId) {
        departments.requireEstablishment(scope, departmentId);
        return coverages.find(scope.requireCompanyId(), departmentId);
    }

    @Override
    public DepartmentCoverage replace(AccessScope scope, CoverageChange change) {
        var coverage = change.coverage();
        var current = get(scope, coverage.departmentId());
        if (current.fingerprint() != change.expectedFingerprint()) {
            throw SchedulingErrors.staleVersion();
        }
        var companyId = scope.requireCompanyId();
        shifts.requireActive(companyId, new HashSet<>(coverage.shiftIds()));
        coverages.replace(companyId, coverage);
        audit.record("coverage.updated", companyId, coverage.departmentId());
        return coverage;
    }
}
