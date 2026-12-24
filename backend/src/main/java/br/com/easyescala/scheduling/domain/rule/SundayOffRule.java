package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.EmployeeDays;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleWeek;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One Sunday off at least every few weeks: law for commerce, good practice for the other companies and for 12x36.
 */
public final class SundayOffRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.workDaysByEmployee().values().stream()
                .flatMap(days -> runsOfSundays(days).stream())
                .filter(run -> context.isInMonth(run.getLast().date()) && context.concerns(run))
                .filter(run -> run.size() >= maxWeeks(context, run))
                .map(run -> violation(context, run))
                .toList();
    }

    private static List<List<DayAssignment>> runsOfSundays(List<DayAssignment> workDays) {
        var runs = new ArrayList<List<DayAssignment>>();
        for (var day : workDays) {
            if (day.date().getDayOfWeek() != DayOfWeek.SUNDAY) {
                continue;
            }
            var previousSunday = day.date().minusDays(ScheduleWeek.DAYS);
            if (runs.isEmpty() || !runs.getLast().getLast().date().equals(previousSunday)) {
                runs.add(new ArrayList<>());
            }
            runs.getLast().add(day);
        }
        return runs;
    }

    private static int maxWeeks(ScheduleContext context, List<DayAssignment> run) {
        var limits = context.rulesOn(run.getLast().date()).sundayOff();
        return context.setup().settings().commerce() ? limits.maxWeeksCommerce() : limits.maxWeeksOther();
    }

    private static Violation violation(ScheduleContext context, List<DayAssignment> run) {
        Map<String, Object> facts = Map.of("sundaysWorked", run.size(), "maxWeeks", maxWeeks(context, run));
        var warning = Violation.legalWarning(RuleCode.SUNDAY_OFF, EmployeeDays.of(run), facts)
                .sourcedFrom(context.rulesOn(run.getLast().date()));
        var isLaw = context.setup().settings().commerce()
                && !context.staff().isTwelveByThirtySix(run.getLast().day());
        return isLaw ? warning : warning.asAdvisory();
    }
}
