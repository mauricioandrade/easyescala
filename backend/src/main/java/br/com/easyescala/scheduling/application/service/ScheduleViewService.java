package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.in.ViewScheduleUseCase;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.shared.tenant.AccessScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ScheduleViewService implements ViewScheduleUseCase {

    private final DepartmentAccess departments;
    private final ScheduleRepositoryPort schedules;
    private final ScheduleMonthLoader months;
    private final ScheduleViewer viewer;

    ScheduleViewService(DepartmentAccess departments, ScheduleRepositoryPort schedules, ScheduleMonthLoader months,
            ScheduleViewer viewer) {
        this.departments = departments;
        this.schedules = schedules;
        this.months = months;
        this.viewer = viewer;
    }

    @Override
    public ScheduleView view(AccessScope scope, ScheduleRef ref) {
        var companyId = scope.requireCompanyId();
        var department = departments.requireActive(scope, ref.departmentId());
        var schedule = schedules.findCurrent(companyId, ref.departmentId(), ref.month())
                .orElseThrow(SchedulingErrors::scheduleNotGenerated);
        return viewer.view(companyId, months.load(scope, department, ref.month()), schedule);
    }
}
