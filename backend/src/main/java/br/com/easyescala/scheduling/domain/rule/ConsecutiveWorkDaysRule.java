package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Maximum number of work days in a row, counting those that began before the month.
 */
public final class ConsecutiveWorkDaysRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream()
                .flatMap(days -> runsOf(days).stream())
                .filter(run -> context.isInMonth(run.getLast().date()) && context.concerns(run))
                .filter(run -> run.size() > maximum(context, run))
                .map(run -> violation(context, run))
                .toList();
    }

    private static List<List<DayAssignment>> runsOf(List<DayAssignment> workDays) {
        var runs = new ArrayList<List<DayAssignment>>();
        for (var day : workDays) {
            var continues = !runs.isEmpty() && runs.getLast().getLast().date().plusDays(1).equals(day.date());
            if (!continues) {
                runs.add(new ArrayList<>());
            }
            runs.getLast().add(day);
        }
        return runs;
    }

    private static int maximum(ScheduleContext context, List<DayAssignment> run) {
        return context.rulesOn(run.getLast().date()).rest().maxConsecutiveWorkDays();
    }

    private static Violation violation(ScheduleContext context, List<DayAssignment> run) {
        Map<String, Object> facts = Map.of(
                "workDays", run.size(),
                "maxWorkDays", maximum(context, run),
                "from", run.getFirst().date().toString(),
                "to", run.getLast().date().toString());
        return Violation.legalWarning(RuleCode.CONSECUTIVE_WORK_DAYS, EmployeeDays.of(run), facts)
                .sourcedFrom(context.rulesOn(run.getLast().date()));
    }
}
