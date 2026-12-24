package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.PatternRepositoryPort;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class PatternPersistenceAdapter implements PatternRepositoryPort {

    private final SchedulePatternJpaRepository repository;
    private final PatternPositionsJdbc positions;
    private final EntityManager entityManager;
    private final Clock clock;

    PatternPersistenceAdapter(SchedulePatternJpaRepository repository, PatternPositionsJdbc positions,
            EntityManager entityManager, Clock clock) {
        this.repository = repository;
        this.positions = positions;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Override
    public List<SchedulePattern> findByStatus(UUID companyId, boolean archived) {
        return withPositions(repository.findByStatus(companyId, archived));
    }

    @Override
    public Optional<SchedulePattern> findById(UUID companyId, UUID patternId) {
        return repository.findByIdAndCompanyId(patternId, companyId).map(List::of).map(this::withPositions)
                .map(List::getFirst);
    }

    @Override
    public List<SchedulePattern> findByIds(UUID companyId, Collection<UUID> patternIds) {
        return withPositions(repository.findByCompanyIdAndIdIn(companyId, patternIds));
    }

    @Override
    public boolean isNameTaken(UUID companyId, String name, UUID excludedPatternId) {
        return repository.isNameTaken(companyId, name, excludedPatternId);
    }

    @Override
    public SchedulePattern save(UUID companyId, SchedulePattern pattern) {
        var existing = repository.findByIdAndCompanyId(pattern.id(), companyId);
        existing.ifPresent(entity -> entityManager.lock(entity, LockModeType.OPTIMISTIC_FORCE_INCREMENT));
        var entity = existing.orElseGet(() -> new SchedulePatternEntity(companyId, pattern, clock.instant()));
        entity.apply(pattern);
        var saved = repository.saveAndFlush(entity);
        positions.replace(saved, pattern.definition().positions());
        return saved.toDomain(pattern.definition().positions());
    }

    private List<SchedulePattern> withPositions(List<SchedulePatternEntity> entities) {
        var byPattern = positions.findByPatterns(entities.stream().map(SchedulePatternEntity::getId).toList());
        return entities.stream().map(entity -> entity.toDomain(byPattern.getOrDefault(entity.getId(), List.of())))
                .toList();
    }
}
