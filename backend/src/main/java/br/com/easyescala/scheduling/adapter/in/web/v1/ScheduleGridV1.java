package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayType;
import br.com.easyescala.scheduling.domain.LockReason;
import br.com.easyescala.scheduling.domain.ScheduleStatus;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * The whole schedule of a department in a month. Without a schedule of the previous month, the rules that look back
 * only saw the days of this one. Times are HH:mm and durations are in minutes.
 */
record ScheduleGridV1(ScheduleDepartmentV1 department, YearMonth month, ScheduleStatus status, Instant publishedAt,
        PublisherV1 publishedBy, GridSettingsV1 settings, List<GridDayV1> days, List<ShiftRefV1> shifts,
        List<GridRowV1> rows, List<GridCoverageV1> coverage, List<ViolationV1> violations,
        boolean previousMonthScheduled) {

    record ScheduleDepartmentV1(UUID id, String name) {
    }

    record PublisherV1(UUID id, String name) {
    }

    record GridSettingsV1(DayOfWeek weekStart) {
    }

    record GridDayV1(LocalDate date, DayType dayType, String holidayName) {
    }

    record ShiftRefV1(UUID id, String code, String name, boolean archived) {
    }

    record GridRowV1(UUID employeeId, String name, String jobTitle, String patternName, List<GridCellV1> cells,
            GridTotalsV1 totals, int holidayBalance) {
    }

    /**
     * A locked day has a reason and no kind.
     */
    record GridCellV1(LocalDate date, DayKind kind, UUID shiftId, String start, String end, String breakStart,
            LockReason locked) {
    }

    record GridTotalsV1(List<WeekTotalV1> weeks, long monthMinutes, long nightMinutes) {
    }

    record WeekTotalV1(LocalDate start, long minutes) {
    }

    record GridCoverageV1(LocalDate date, UUID shiftId, int required, int scheduled, List<BreakGapV1> breakGaps) {
    }

    record BreakGapV1(String time, int working) {
    }
}
