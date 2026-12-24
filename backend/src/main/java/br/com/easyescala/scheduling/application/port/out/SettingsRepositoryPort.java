package br.com.easyescala.scheduling.application.port.out;

import br.com.easyescala.scheduling.domain.ScheduleSettings;
import java.util.Optional;
import java.util.UUID;

public interface SettingsRepositoryPort {

    Optional<ScheduleSettings> find(UUID companyId);

    /**
     * Saves the settings if the stored version still equals {@code settings.version()}; returns the new version.
     */
    ScheduleSettings save(UUID companyId, ScheduleSettings settings);
}
