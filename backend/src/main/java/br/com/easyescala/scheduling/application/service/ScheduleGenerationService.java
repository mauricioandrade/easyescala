package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.GenerateScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.application.service.DraftGenerator.Selection;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ScheduleGenerationService implements GenerateScheduleUseCase {

    private final DepartmentAccess departments;
    private final ScheduleRepositoryPort schedules;
    private final ScheduleMonthLoader months;
    private final DraftGenerator generator;
    private final ScheduleViewer viewer;
    private final AuditPort audit;

    ScheduleGenerationService(DepartmentAccess departments, ScheduleRepositoryPort schedules,
            ScheduleMonthLoader months, DraftGenerator generator, ScheduleViewer viewer, AuditPort audit) {
        this.departments = departments;
        this.schedules = schedules;
        this.months = months;
        this.generator = generator;
        this.viewer = viewer;
        this.audit = audit;
    }

    @Override
    public ScheduleView generate(AccessScope scope, ScheduleRef ref) {
        var companyId = scope.requireCompanyId();
        var department = departments.requireActive(scope, ref.departmentId());
        if (schedules.findCurrent(companyId, ref.departmentId(), ref.month()).isPresent()) {
            throw SchedulingErrors.scheduleExists();
        }
        var month = months.load(scope, department, ref.month());
        var schedule = MonthlySchedule.draft(ref.departmentId(), ref.month());
        schedules.create(companyId, schedule, generator.generate(companyId, month));
        audit.record("schedule.generated", companyId, schedule.id());
        return viewer.view(companyId, month, schedule);
    }

    @Override
    public ScheduleView regenerate(AccessScope scope, Regeneration request) {
        var companyId = scope.requireCompanyId();
        var ref = request.schedule();
        var department = departments.requireActive(scope, ref.departmentId());
        var current = requireEditable(companyId, request);
        var month = months.load(scope, department, ref.month());
        if (!month.staff().employeeIds().containsAll(request.employeeIds())) {
            throw new NotFoundException();
        }
        var kept = month.staff().completeMonth(schedules.findDays(companyId, current.id())).stream()
                .filter(day -> !request.employeeIds().contains(day.employeeId())).toList();
        var days = generator.generate(companyId, month, new Selection(request.employeeIds(), kept));
        var saved = schedules.replaceEmployees(companyId, current, days);
        audit.record("schedule.regenerated", companyId, saved.id());
        return viewer.view(companyId, month, saved);
    }

    private MonthlySchedule requireEditable(UUID companyId, Regeneration request) {
        var ref = request.schedule();
        var schedule = schedules.findCurrent(companyId, ref.departmentId(), ref.month())
                .orElseThrow(SchedulingErrors::scheduleNotGenerated);
        if (!schedule.isDraft()) {
            throw SchedulingErrors.schedulePublished();
        }
        if (schedule.version() != request.expectedVersion()) {
            throw SchedulingErrors.staleVersion();
        }
        return schedule;
    }
}
