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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ScheduleGenerationService implements GenerateScheduleUseCase {

    private final ScheduleOpener opener;
    private final ScheduleRepositoryPort schedules;
    private final DraftGenerator generator;
    private final ScheduleViewer viewer;
    private final AuditPort audit;

    ScheduleGenerationService(ScheduleOpener opener, ScheduleRepositoryPort schedules,
            DraftGenerator generator, ScheduleViewer viewer, AuditPort audit) {
        this.opener = opener;
        this.schedules = schedules;
        this.generator = generator;
        this.viewer = viewer;
        this.audit = audit;
    }

    @Override
    public ScheduleView generate(AccessScope scope, ScheduleRef ref) {
        var companyId = scope.requireCompanyId();
        var month = opener.openMonth(scope, ref);
        if (schedules.findCurrent(companyId, ref.departmentId(), ref.month()).isPresent()) {
            throw SchedulingErrors.scheduleExists();
        }
        var schedule = MonthlySchedule.draft(ref.departmentId(), ref.month());
        schedules.create(companyId, schedule, generator.generate(companyId, month));
        audit.record("schedule.generated", companyId, schedule.id());
        return viewer.view(companyId, month, schedule);
    }

    @Override
    public ScheduleView regenerate(AccessScope scope, Regeneration request) {
        var companyId = scope.requireCompanyId();
        var open = opener.openDraft(scope, request.schedule(), request.expectedVersion());
        var current = open.schedule();
        var month = open.month();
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
}
