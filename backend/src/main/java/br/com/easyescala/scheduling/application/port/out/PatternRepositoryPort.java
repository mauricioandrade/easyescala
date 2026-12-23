package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.SchedulePattern;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatternRepositoryPort {

    List<SchedulePattern> findByStatus(UUID companyId, boolean archived);

    Optional<SchedulePattern> findById(UUID companyId, UUID patternId);

    List<SchedulePattern> findByIds(UUID companyId, Collection<UUID> patternIds);

    boolean isNameTaken(UUID companyId, String name, UUID excludedPatternId);

    /**
     * Inserts or updates the pattern with its positions and returns it with its new version.
     */
    SchedulePattern save(UUID companyId, SchedulePattern pattern);
}
