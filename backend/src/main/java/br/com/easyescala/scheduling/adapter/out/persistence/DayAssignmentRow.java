package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.domain.BreakTime;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.DayRef;
import br.com.easyescala.scheduling.domain.WorkSegment;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A day joined with one of its segments: a day with several segments has one row for each.
 */
record DayAssignmentRow(UUID id, UUID departmentId, DayAssignment day) {

    static DayAssignmentRow of(ResultSet row) throws SQLException {
        var ref = new DayRef(row.getObject("employee_id", UUID.class), row.getObject("date", LocalDate.class));
        var kind = DayKind.valueOf(row.getString("kind"));
        var day = kind == DayKind.WORK ? workDay(ref, row) : DayAssignment.of(ref, kind);
        return new DayAssignmentRow(row.getObject("id", UUID.class), row.getObject("department_id", UUID.class), day);
    }

    static List<ScheduledDay> toDays(List<DayAssignmentRow> rows) {
        return rows.stream().collect(Collectors.toMap(DayAssignmentRow::id, Function.identity(),
                        DayAssignmentRow::withSegmentsOf, LinkedHashMap::new)).values().stream()
                .map(row -> new ScheduledDay(row.departmentId(), row.day())).toList();
    }

    private static DayAssignment workDay(DayRef ref, ResultSet row) throws SQLException {
        var segment = new WorkSegment(row.getObject("start_at", LocalDateTime.class),
                row.getObject("end_at", LocalDateTime.class));
        var breakTime = new BreakTime(row.getObject("break_start", LocalDateTime.class),
                Duration.ofMinutes(row.getInt("break_minutes")));
        return DayAssignment.work(ref, row.getObject("shift_id", UUID.class), segment, breakTime);
    }

    private DayAssignmentRow withSegmentsOf(DayAssignmentRow next) {
        var segments = Stream.concat(day.segments().stream(), next.day().segments().stream()).toList();
        return new DayAssignmentRow(id, departmentId,
                new DayAssignment(day.day(), day.kind(), day.shiftId(), segments, day.breakTime()));
    }
}
