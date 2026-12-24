package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.ScheduleSettings;
import java.util.UUID;

/**
 * Schedule settings of the company. The requested settings carry the version they were read at.
 */
public interface ManageSettingsUseCase {

    ScheduleSettings get(UUID companyId);

    ScheduleSettings update(UUID companyId, ScheduleSettings requested);
}
