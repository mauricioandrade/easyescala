package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.PatternDefinition;
import br.com.easyescala.scheduling.domain.PatternTemplate;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import java.util.List;
import java.util.UUID;

/**
 * Schedule patterns of the company, written only by the company admin.
 */
public interface ManagePatternsUseCase {

    List<SchedulePattern> list(UUID companyId, boolean archived);

    List<PatternTemplate> templates();

    SchedulePattern create(UUID companyId, PatternDefinition definition);

    SchedulePattern update(UUID companyId, PatternChange change);

    SchedulePattern archive(UUID companyId, UUID patternId);

    SchedulePattern reactivate(UUID companyId, UUID patternId);

    /**
     * A new definition for a pattern, accepted only if the pattern is still at the expected version.
     */
    record PatternChange(UUID patternId, long expectedVersion, PatternDefinition definition) {
    }
}
