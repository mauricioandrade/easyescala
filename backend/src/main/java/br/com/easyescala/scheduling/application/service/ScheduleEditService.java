package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.EditScheduleUseCase;
import br.com.easyescala.scheduling.application.port.in.ScheduleRefusedException;
import br.com.easyescala.scheduling.application.port.in.ScheduleRefusedException.Reason;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.application.service.DayEditor.Draft;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayChange;
import br.com.easyescala.scheduling.domain.DayRef;
import br.com.easyescala.scheduling.domain.MonthStaff;
import br.com.easyescala.scheduling.domain.ScheduleDataException;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ScheduleEditService implements EditScheduleUseCase {

    private final ScheduleOpener opener;
    private final ScheduleRepositoryPort schedules;
    private final DayEditor editor;
    private final ScheduleViewer viewer;

    ScheduleEditService(ScheduleOpener opener, ScheduleRepositoryPort schedules, DayEditor editor,
            ScheduleViewer viewer) {
        this.opener = opener;
        this.schedules = schedules;
        this.editor = editor;
        this.viewer = viewer;
    }

    @Override
    public ScheduleView edit(AccessScope scope, Edition request) {
        var companyId = scope.requireCompanyId();
        var open = opener.openDraft(scope, request.schedule(), request.expectedVersion());
        var schedule = open.schedule();
        var month = open.month();
        requireEditableDays(month.staff(), request.changes());
        var draft = new Draft(companyId, month,
                month.staff().completeMonth(schedules.findDays(companyId, schedule.id())));
        var edited = editor.apply(draft, request.changes());
        var view = viewer.preview(draft, schedule, edited);
        requirePossible(view, edited);
        return viewer.withBalances(companyId,
                view.withSchedule(schedules.replaceDays(companyId, schedule, edited)));
    }

    private static void requireEditableDays(MonthStaff staff, List<DayChange> changes) {
        var allowed = staff.window();
        var seen = new HashSet<DayRef>();
        for (var change : changes) {
            var day = change.day();
            if (!staff.employeeIds().contains(day.employeeId())) {
                throw new NotFoundException();
            }
            if (!staff.month().equals(YearMonth.from(day.date())) || !seen.add(day)) {
                throw new ScheduleDataException("invalid-day-change", "date",
                        "Cada dia deve ser do mês da escala e aparecer uma vez só.");
            }
            if (!allowed.isAllowed(day)) {
                throw SchedulingErrors.dayLocked();
            }
        }
    }

    private static void requirePossible(ScheduleView view, List<DayAssignment> edited) {
        var days = edited.stream().map(DayAssignment::day).collect(Collectors.toSet());
        var blocking = view.violations().stream().filter(violation -> violation.severity() == Severity.BLOCKING)
                .filter(violation -> violation.concernsAny(days)).toList();
        if (!blocking.isEmpty()) {
            throw new ScheduleRefusedException(Reason.BLOCKING_VIOLATION, blocking);
        }
    }
}
