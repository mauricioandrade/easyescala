package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.scheduling.domain.WorkSegment;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Two periods of the same person cannot overlap, such as a shift crossing midnight and the next day's shift, even if
 * that day is in another schedule.
 */
public final class OverlapRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        var violations = new ArrayList<Violation>();
        for (var periods : periodsByEmployee(context)) {
            for (var index = 1; index < periods.size(); index++) {
                if (overlaps(context, periods.get(index - 1), periods.get(index))) {
                    violations.add(overlap(periods.get(index - 1), periods.get(index)));
                }
            }
        }
        return violations;
    }

    private static List<List<Entry<DayAssignment, WorkSegment>>> periodsByEmployee(ScheduleContext context) {
        var month = context.workDaysByEmployee().values().stream().flatMap(List::stream);
        return Stream.concat(month, context.elsewhere().nextMonth().stream())
                .collect(Collectors.groupingBy(DayAssignment::employeeId)).values().stream()
                .map(OverlapRule::periods).toList();
    }

    private static List<Entry<DayAssignment, WorkSegment>> periods(List<DayAssignment> days) {
        return days.stream().filter(DayAssignment::isWork)
                .flatMap(day -> day.segments().stream().map(segment -> Map.entry(day, segment)))
                .sorted(Comparator.comparing(entry -> entry.getValue().start()))
                .toList();
    }

    private static boolean overlaps(ScheduleContext context, Entry<DayAssignment, WorkSegment> previous,
            Entry<DayAssignment, WorkSegment> next) {
        return context.concerns(List.of(previous.getKey(), next.getKey()))
                && next.getValue().start().isBefore(previous.getValue().end());
    }

    private static Violation overlap(Entry<DayAssignment, WorkSegment> previous,
            Entry<DayAssignment, WorkSegment> next) {
        var dates = List.of(previous.getKey().date(), next.getKey().date());
        Map<String, Object> facts = Map.of("firstEnd", previous.getValue().end().toString(),
                "secondStart", next.getValue().start().toString());
        return new Violation(RuleCode.SHIFT_OVERLAP, Severity.BLOCKING, next.getKey().employeeId(), dates, facts,
                null, false);
    }
}
