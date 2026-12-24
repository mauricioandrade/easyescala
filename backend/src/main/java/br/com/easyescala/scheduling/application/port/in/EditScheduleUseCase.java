package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.DayChange;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.List;

/**
 * Changes days of a draft in a batch: all of them or none.
 */
public interface EditScheduleUseCase {

    /**
     * @throws ScheduleRefusedException if a changed day would become impossible
     */
    ScheduleView edit(AccessScope scope, Edition request);

    record Edition(ScheduleRef schedule, long expectedVersion, List<DayChange> changes) {
    }
}
