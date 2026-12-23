package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.shared.error.NotFoundException;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class PatternShifts {

    private final ShiftRepositoryPort shifts;

    PatternShifts(ShiftRepositoryPort shifts) {
        this.shifts = shifts;
    }

    void requireActive(UUID companyId, Set<UUID> shiftIds) {
        var found = shifts.findByIds(companyId, shiftIds);
        if (found.size() != shiftIds.size()) {
            throw new NotFoundException();
        }
        if (found.stream().anyMatch(Shift::isArchived)) {
            throw SchedulingErrors.shiftArchived();
        }
    }
}
