package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class DraftAccess {

    private final ScheduleRepositoryPort schedules;

    DraftAccess(ScheduleRepositoryPort schedules) {
        this.schedules = schedules;
    }

    MonthlySchedule requireEditable(UUID companyId, ScheduleRef ref, long expectedVersion) {
        var schedule = schedules.findCurrent(companyId, ref.departmentId(), ref.month())
                .orElseThrow(SchedulingErrors::scheduleNotGenerated);
        if (!schedule.isDraft()) {
            throw SchedulingErrors.schedulePublished();
        }
        if (schedule.version() != expectedVersion) {
            throw SchedulingErrors.staleVersion();
        }
        return schedule;
    }
}
