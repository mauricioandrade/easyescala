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

    private final DepartmentAccess departments;
    private final DraftAccess drafts;
    private final ScheduleRepositoryPort schedules;
    private final ScheduleMonthLoader months;
    private final DayEditor editor;
    private final ScheduleViewer viewer;

    ScheduleEditService(DepartmentAccess departments, DraftAccess drafts, ScheduleRepositoryPort schedules,
            ScheduleMonthLoader months, DayEditor editor, ScheduleViewer viewer) {
        this.departments = departments;
        this.drafts = drafts;
        this.schedules = schedules;
        this.months = months;
        this.editor = editor;
        this.viewer = viewer;
    }

    @Override
    public ScheduleView edit(AccessScope scope, Edition request) {
        var companyId = scope.requireCompanyId();
        var department = departments.requireActive(scope, request.schedule().departmentId());
        var schedule = drafts.requireEditable(companyId, request.schedule(), request.expectedVersion());
        var month = months.load(scope, department, request.schedule().month());
        requireEditableDays(month.staff(), request.changes());
        var draft = new Draft(companyId, month,
                month.staff().completeMonth(schedules.findDays(companyId, schedule.id())));
        var edited = editor.apply(draft, request.changes());
        var view = viewer.preview(draft, schedule, edited);
        requirePossible(view, edited);
        return view.withSchedule(schedules.replaceDays(companyId, schedule, edited));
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
