package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.KnownWarningsUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.KnownWarningRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.KnownWarningRepositoryPort.Revocation;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.application.port.out.RosterPort.Period;
import br.com.easyescala.scheduling.domain.KnownWarning;
import br.com.easyescala.scheduling.domain.KnownWarningRecord;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class KnownWarningService implements KnownWarningsUseCase {

    private static final int MONTHS_AHEAD = 12;

    private final KnownWarningRepositoryPort warnings;
    private final DepartmentAccess departments;
    private final RosterPort roster;
    private final AuditPort audit;
    private final Clock clock;

    KnownWarningService(KnownWarningRepositoryPort warnings, DepartmentAccess departments, RosterPort roster,
            AuditPort audit, Clock clock) {
        this.warnings = warnings;
        this.departments = departments;
        this.roster = roster;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentWarning> list(AccessScope scope, UUID departmentId) {
        departments.requireActive(scope, departmentId);
        var today = LocalDate.now(clock);
        var staff = roster.staffOf(scope, departmentId, new Period(today, today.plusMonths(MONTHS_AHEAD)));
        return warnings.findActive(scope.requireCompanyId()).stream()
                .map(record -> new DepartmentWarning(record, staff.stream()
                        .filter(member -> record.warning().employeeIds().contains(member.employeeId())).toList()))
                .filter(warning -> !warning.employees().isEmpty()).toList();
    }

    @Override
    public KnownWarningRecord create(AccessScope scope, NewKnownWarning request) {
        if (!request.code().isLegalWarning()) {
            throw SchedulingErrors.notALegalWarning();
        }
        requireWritable(scope, request.employeeIds());
        var companyId = scope.requireCompanyId();
        var warning = new KnownWarning(UUID.randomUUID(), request.code(), request.employeeIds());
        var record = new KnownWarningRecord(warning, request.reason(), scope.userId(), clock.instant());
        warnings.add(companyId, record);
        audit.record("known-warning.created", companyId, warning.id());
        return record;
    }

    @Override
    public void revoke(AccessScope scope, UUID id) {
        var companyId = scope.requireCompanyId();
        var warning = warnings.findActive(companyId).stream().map(KnownWarningRecord::warning)
                .filter(candidate -> candidate.id().equals(id)).findFirst().orElseThrow(NotFoundException::new);
        if (!scope.allDepartments()) {
            requireWritable(scope, warning.employeeIds());
        }
        warnings.revoke(companyId, id, new Revocation(clock.instant(), scope.userId()));
        audit.record("known-warning.revoked", companyId, id);
    }

    private void requireWritable(AccessScope scope, Set<UUID> employeeIds) {
        if (!employeeIds.stream().allMatch(employeeId -> roster.isWritable(scope, employeeId))) {
            throw new NotFoundException();
        }
    }
}
