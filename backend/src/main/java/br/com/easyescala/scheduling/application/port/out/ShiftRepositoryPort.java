package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.Shift;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftRepositoryPort {

    List<Shift> findByStatus(UUID companyId, boolean archived);

    Optional<Shift> findById(UUID companyId, UUID shiftId);

    boolean isActiveCodeTaken(UUID companyId, String code, UUID excludedShiftId);

    /**
     * Inserts or updates the shift and returns it with its new version.
     */
    Shift save(UUID companyId, Shift shift);
}
