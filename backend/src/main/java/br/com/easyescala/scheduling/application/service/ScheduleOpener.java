package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.shared.tenant.AccessScope;
import org.springframework.stereotype.Component;

@Component
class ScheduleOpener {

    private final DepartmentAccess departments;
    private final ScheduleRepositoryPort schedules;
    private final ScheduleMonthLoader months;

    ScheduleOpener(DepartmentAccess departments, ScheduleRepositoryPort schedules, ScheduleMonthLoader months) {
        this.departments = departments;
        this.schedules = schedules;
        this.months = months;
    }

    /**
     * The month of the department, with or without a schedule.
     */
    ScheduleMonth openMonth(AccessScope scope, ScheduleRef ref) {
        return months.load(scope, departments.requireActive(scope, ref.departmentId()), ref.month());
    }

    OpenSchedule open(AccessScope scope, ScheduleRef ref) {
        var month = openMonth(scope, ref);
        var schedule = schedules.findCurrent(scope.requireCompanyId(), ref.departmentId(), ref.month())
                .orElseThrow(SchedulingErrors::scheduleNotGenerated);
        return new OpenSchedule(schedule, month);
    }

    /**
     * The schedule, if it is still a draft in the version the user saw.
     */
    OpenSchedule openDraft(AccessScope scope, ScheduleRef ref, long expectedVersion) {
        var open = open(scope, ref);
        if (!open.schedule().isDraft()) {
            throw SchedulingErrors.schedulePublished();
        }
        if (open.schedule().version() != expectedVersion) {
            throw SchedulingErrors.staleVersion();
        }
        return open;
    }

    record OpenSchedule(MonthlySchedule schedule, ScheduleMonth month) {
    }
}
