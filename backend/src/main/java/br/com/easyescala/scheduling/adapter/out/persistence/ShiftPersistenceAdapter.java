package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.ShiftRepositoryPort;
import br.com.easyescala.scheduling.domain.Shift;
import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ShiftPersistenceAdapter implements ShiftRepositoryPort {

    private final ShiftJpaRepository repository;
    private final Clock clock;

    ShiftPersistenceAdapter(ShiftJpaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public List<Shift> findByStatus(UUID companyId, boolean archived) {
        return repository.findByStatus(companyId, archived).stream().map(ShiftEntity::toDomain).toList();
    }

    @Override
    public Optional<Shift> findById(UUID companyId, UUID shiftId) {
        return repository.findByIdAndCompanyId(shiftId, companyId).map(ShiftEntity::toDomain);
    }

    @Override
    public List<Shift> findByIds(UUID companyId, Collection<UUID> shiftIds) {
        return repository.findByCompanyIdAndIdIn(companyId, shiftIds).stream().map(ShiftEntity::toDomain).toList();
    }

    @Override
    public boolean isActiveCodeTaken(UUID companyId, String code, UUID excludedShiftId) {
        return repository.isActiveCodeTaken(companyId, code, excludedShiftId);
    }

    @Override
    public Shift save(UUID companyId, Shift shift) {
        var entity = repository.findByIdAndCompanyId(shift.id(), companyId)
                .orElseGet(() -> new ShiftEntity(companyId, shift, clock.instant()));
        entity.apply(shift);
        return repository.saveAndFlush(entity).toDomain();
    }
}
