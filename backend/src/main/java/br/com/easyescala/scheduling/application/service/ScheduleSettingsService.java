package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ManageSettingsUseCase;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.SettingsRepositoryPort;
import br.com.easyescala.scheduling.domain.ScheduleSettings;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ScheduleSettingsService implements ManageSettingsUseCase {

    private final SettingsRepositoryPort settings;
    private final AuditPort audit;

    ScheduleSettingsService(SettingsRepositoryPort settings, AuditPort audit) {
        this.settings = settings;
        this.audit = audit;
    }

    @Override
    @Transactional(readOnly = true)
    public ScheduleSettings get(UUID companyId) {
        return settings.find(companyId).orElse(ScheduleSettings.DEFAULT);
    }

    @Override
    public ScheduleSettings update(UUID companyId, ScheduleSettings requested) {
        if (get(companyId).version() != requested.version()) {
            throw SchedulingErrors.staleVersion();
        }
        var saved = settings.save(companyId, requested);
        audit.record("schedule-settings.updated", companyId, companyId);
        return saved;
    }
}
