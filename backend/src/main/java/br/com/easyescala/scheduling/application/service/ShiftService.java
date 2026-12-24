package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ManageShiftsUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.ShiftDefinition;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ShiftService implements ManageShiftsUseCase {

    private final ShiftRepositoryPort shifts;
    private final AuditPort audit;
    private final Clock clock;

    ShiftService(ShiftRepositoryPort shifts, AuditPort audit, Clock clock) {
        this.shifts = shifts;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shift> list(UUID companyId, boolean archived) {
        return shifts.findByStatus(companyId, archived);
    }

    @Override
    public Shift create(UUID companyId, ShiftDefinition definition) {
        var shift = Shift.create(definition);
        requireFreeCode(companyId, shift);
        return saved("shift.created", companyId, shift);
    }

    @Override
    public Shift update(UUID companyId, ShiftChange change) {
        var current = find(companyId, change.shiftId());
        if (current.version() != change.expectedVersion()) {
            throw SchedulingErrors.staleVersion();
        }
        var shift = current.redefine(change.definition());
        if (!shift.isArchived()) {
            requireFreeCode(companyId, shift);
        }
        return saved("shift.updated", companyId, shift);
    }

    @Override
    public Shift archive(UUID companyId, UUID shiftId) {
        var current = find(companyId, shiftId);
        return current.isArchived() ? current : saved("shift.archived", companyId, current.archive(clock.instant()));
    }

    @Override
    public Shift reactivate(UUID companyId, UUID shiftId) {
        var current = find(companyId, shiftId);
        if (!current.isArchived()) {
            return current;
        }
        requireFreeCode(companyId, current);
        return saved("shift.reactivated", companyId, current.reactivate());
    }

    private Shift find(UUID companyId, UUID shiftId) {
        return shifts.findById(companyId, shiftId).orElseThrow(NotFoundException::new);
    }

    private void requireFreeCode(UUID companyId, Shift shift) {
        if (shifts.isActiveCodeTaken(companyId, shift.definition().code(), shift.id())) {
            throw SchedulingErrors.shiftCodeTaken();
        }
    }

    private Shift saved(String auditType, UUID companyId, Shift shift) {
        var saved = shifts.save(companyId, shift);
        audit.record(auditType, companyId, saved.id());
        return saved;
    }
}
