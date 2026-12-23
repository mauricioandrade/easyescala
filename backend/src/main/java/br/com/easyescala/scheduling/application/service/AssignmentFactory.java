package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase.NewAssignment;
import br.com.easyescala.scheduling.application.port.out.PatternRepositoryPort;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.ScheduleDataException;
import br.com.easyescala.scheduling.domain.Validity;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class AssignmentFactory {

    private final PatternRepositoryPort patterns;
    private final ActiveShifts shifts;
    private final Clock clock;

    AssignmentFactory(PatternRepositoryPort patterns, ActiveShifts shifts, Clock clock) {
        this.patterns = patterns;
        this.shifts = shifts;
        this.clock = clock;
    }

    PatternAssignment create(UUID companyId, NewAssignment request) {
        if (request.validFrom().isBefore(LocalDate.now(clock))) {
            throw new ScheduleDataException("valid-from-in-past", "validFrom",
                    "O padrão só pode começar a valer de hoje em diante.");
        }
        var pattern = patterns.findById(companyId, request.patternId()).orElseThrow(NotFoundException::new);
        if (pattern.isArchived()) {
            throw SchedulingErrors.patternArchived();
        }
        var assignment = new PatternAssignment(UUID.randomUUID(), request.employeeId(), pattern, request.anchor(),
                Validity.startingOn(request.validFrom()), request.overrides());
        shifts.requireActive(companyId, assignment.overrideShiftIds());
        return assignment;
    }
}
