package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ManagePatternsUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.PatternRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.PatternUsagePort;
import br.com.easyescala.scheduling.domain.PatternDefinition;
import br.com.easyescala.scheduling.domain.PatternTemplate;
import br.com.easyescala.scheduling.domain.PatternTemplates;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class PatternService implements ManagePatternsUseCase {

    private final PatternRepositoryPort patterns;
    private final PatternUsagePort usage;
    private final PatternShifts patternShifts;
    private final AuditPort audit;
    private final Clock clock;

    PatternService(PatternRepositoryPort patterns, PatternUsagePort usage, PatternShifts patternShifts,
            AuditPort audit, Clock clock) {
        this.patterns = patterns;
        this.usage = usage;
        this.patternShifts = patternShifts;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchedulePattern> list(UUID companyId, boolean archived) {
        return patterns.findByStatus(companyId, archived);
    }

    @Override
    public List<PatternTemplate> templates() {
        return PatternTemplates.all();
    }

    @Override
    public SchedulePattern create(UUID companyId, PatternDefinition definition) {
        var pattern = SchedulePattern.create(definition);
        requireValid(companyId, pattern);
        return saved("pattern.created", companyId, pattern);
    }

    @Override
    public SchedulePattern update(UUID companyId, PatternChange change) {
        var current = find(companyId, change.patternId());
        if (current.version() != change.expectedVersion()) {
            throw SchedulingErrors.staleVersion();
        }
        var lengthChanged = current.definition().length() != change.definition().length();
        if (lengthChanged && usage.isInUse(companyId, current.id())) {
            throw SchedulingErrors.patternLengthLocked();
        }
        var pattern = current.redefine(change.definition());
        requireValid(companyId, pattern);
        return saved("pattern.updated", companyId, pattern);
    }

    @Override
    public SchedulePattern archive(UUID companyId, UUID patternId) {
        var current = find(companyId, patternId);
        return current.isArchived() ? current
                : saved("pattern.archived", companyId, current.archive(clock.instant()));
    }

    @Override
    public SchedulePattern reactivate(UUID companyId, UUID patternId) {
        var current = find(companyId, patternId);
        return current.isArchived() ? saved("pattern.reactivated", companyId, current.reactivate()) : current;
    }

    private SchedulePattern find(UUID companyId, UUID patternId) {
        return patterns.findById(companyId, patternId).orElseThrow(NotFoundException::new);
    }

    private void requireValid(UUID companyId, SchedulePattern pattern) {
        if (patterns.isNameTaken(companyId, pattern.definition().name(), pattern.id())) {
            throw SchedulingErrors.patternNameTaken();
        }
        patternShifts.requireActive(companyId, pattern.definition().shiftIds());
    }

    private SchedulePattern saved(String auditType, UUID companyId, SchedulePattern pattern) {
        var saved = patterns.save(companyId, pattern);
        audit.record(auditType, companyId, saved.id());
        return saved;
    }
}
