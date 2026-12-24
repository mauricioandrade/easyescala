package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.BreakGapV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridCoverageV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridDayV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridSettingsV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.PublisherV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.ScheduleDepartmentV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.ShiftRefV1;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthlySchedule.Publication;
import br.com.easyescala.scheduling.domain.ShiftStaffing;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

final class ScheduleGridMapperV1 {

    private ScheduleGridMapperV1() {
    }

    static ScheduleGridV1 toGrid(ScheduleView view) {
        var schedule = view.schedule();
        var department = view.month().department();
        var publication = Optional.ofNullable(schedule.publication());
        return new ScheduleGridV1(new ScheduleDepartmentV1(department.id(), department.name()), schedule.month(),
                schedule.status(), publication.map(Publication::at).orElse(null),
                publication.map(it -> new PublisherV1(it.by(), view.publisherName())).orElse(null),
                new GridSettingsV1(view.context().setup().settings().weekStart()), days(view), shifts(view),
                new GridRowsV1(view).rows(), ShiftStaffing.of(view.context()).stream()
                        .map(ScheduleGridMapperV1::coverage).toList(),
                view.violations().stream().map(ViolationV1::from).toList(), view.previousMonthScheduled());
    }

    private static List<GridDayV1> days(ScheduleView view) {
        return view.context().monthDates().stream()
                .map(date -> new GridDayV1(date, view.context().calendar().dayType(date),
                        view.month().holidayNames().get(date)))
                .toList();
    }

    private static List<ShiftRefV1> shifts(ScheduleView view) {
        var used = view.context().monthDays().stream().filter(DayAssignment::isWork).map(DayAssignment::shiftId)
                .collect(Collectors.toSet());
        return view.context().setup().shifts().values().stream()
                .filter(shift -> !shift.isArchived() || used.contains(shift.id()))
                .map(shift -> new ShiftRefV1(shift.id(), shift.definition().code(), shift.definition().name(),
                        shift.isArchived()))
                .sorted(Comparator.comparing(ShiftRefV1::code).thenComparing(ShiftRefV1::archived)).toList();
    }

    private static GridCoverageV1 coverage(ShiftStaffing staffing) {
        var gaps = staffing.breakTimes().stream().filter(time -> staffing.workingAt(time) < staffing.required())
                .map(time -> new BreakGapV1(HourMinute.format(time), staffing.workingAt(time))).toList();
        return new GridCoverageV1(staffing.date(), staffing.shiftId(), staffing.required(),
                staffing.scheduled().size(), gaps);
    }
}
