package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridCellV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridRowV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridTotalsV1;
import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.WeekTotalV1;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.PlannedTotals;
import br.com.easyescala.scheduling.domain.StaffMember;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

final class GridRowsV1 {

    private final ScheduleView view;
    private final Map<UUID, List<DayAssignment>> daysByEmployee;

    GridRowsV1(ScheduleView view) {
        this.view = view;
        this.daysByEmployee = view.context().daysByEmployee();
    }

    List<GridRowV1> rows() {
        return view.month().staff().members().stream().map(this::row).toList();
    }

    private GridRowV1 row(StaffMember member) {
        var days = daysByEmployee.getOrDefault(member.employeeId(), List.of());
        var byDate = days.stream().filter(view.context()::isOwn)
                .collect(Collectors.toMap(DayAssignment::date, Function.identity()));
        var cells = view.context().monthDates().stream()
                .map(date -> byDate.containsKey(date) ? cell(byDate.get(date)) : locked(member, date)).toList();
        return new GridRowV1(member.employeeId(), member.name(), member.jobTitle(),
                view.month().staff().patternNameOf(member).orElse(null), cells,
                totals(PlannedTotals.of(view.context(), days)),
                view.holidayBalances().get(member.employeeId()).owedDays());
    }

    private static GridCellV1 locked(StaffMember member, LocalDate date) {
        return new GridCellV1(date, null, null, null, null, null, member.lockedDays().get(date));
    }

    static GridCellV1 cell(DayAssignment day) {
        if (!day.isWork()) {
            return new GridCellV1(day.date(), day.kind(), null, null, null, null, null);
        }
        return new GridCellV1(day.date(), day.kind(), day.shiftId(),
                HourMinute.format(day.segments().getFirst().start()), HourMinute.format(day.segments().getLast().end()),
                HourMinute.format(day.breakTime().start()), null);
    }

    private static GridTotalsV1 totals(PlannedTotals totals) {
        var weeks = totals.weeks().stream().map(week -> new WeekTotalV1(week.start(), week.worked().toMinutes()))
                .toList();
        return new GridTotalsV1(weeks, totals.month().toMinutes(), totals.night().toMinutes());
    }
}
