package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Minimum rest between the end of a work day and the start of the next one. An overlap is left to
 * {@link OverlapRule}.
 */
public final class InterShiftRestRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream().flatMap(days -> check(context, days)).toList();
    }

    private static Stream<Violation> check(ScheduleContext context, List<DayAssignment> workDays) {
        return IntStream.range(1, workDays.size())
                .filter(index -> context.isInMonth(workDays.get(index).date()))
                .filter(index -> context.concerns(workDays.subList(index - 1, index + 1)))
                .filter(index -> isShort(context, workDays.get(index - 1), workDays.get(index)))
                .mapToObj(index -> violation(context, workDays.get(index - 1), workDays.get(index)));
    }

    private static boolean isShort(ScheduleContext context, DayAssignment previous, DayAssignment next) {
        var rest = restBetween(previous, next);
        return !rest.isNegative() && rest.compareTo(minimum(context, next)) < 0;
    }

    private static Violation violation(ScheduleContext context, DayAssignment previous, DayAssignment next) {
        Map<String, Object> facts = Map.of(
                "restMinutes", restBetween(previous, next).toMinutes(),
                "requiredMinutes", minimum(context, next).toMinutes(),
                "previousEnd", previous.segments().getLast().end().toString(),
                "nextStart", next.segments().getFirst().start().toString());
        return Violation.legalWarning(RuleCode.INTER_SHIFT_REST, EmployeeDays.of(List.of(previous, next)), facts)
                .sourcedFrom(context.rulesOn(next.date()));
    }

    private static Duration restBetween(DayAssignment previous, DayAssignment next) {
        return Duration.between(previous.segments().getLast().end(), next.segments().getFirst().start());
    }

    private static Duration minimum(ScheduleContext context, DayAssignment next) {
        return context.rulesOn(next.date()).rest().minInterShiftRest();
    }
}
