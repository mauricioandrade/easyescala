package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.Shift;
import br.com.easyescala.scheduling.domain.ShiftDefinition;
import java.util.List;
import java.util.UUID;

/**
 * Shifts of the company, written only by the company admin.
 */
public interface ManageShiftsUseCase {

    List<Shift> list(UUID companyId, boolean archived);

    Shift create(UUID companyId, ShiftDefinition definition);

    Shift update(UUID companyId, ShiftChange change);

    Shift archive(UUID companyId, UUID shiftId);

    Shift reactivate(UUID companyId, UUID shiftId);

    /**
     * A new definition for a shift, accepted only if the shift is still at the expected version.
     */
    record ShiftChange(UUID shiftId, long expectedVersion, ShiftDefinition definition) {
    }
}
