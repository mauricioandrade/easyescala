package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;

/**
 * Work only on days the employee is in the department with an active employment.
 */
public final class OutsideEmploymentRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.monthDays().stream()
                .filter(DayAssignment::isWork)
                .filter(day -> !context.staff().isAllowed(day.day()))
                .map(day -> Violation.blocking(RuleCode.OUTSIDE_EMPLOYMENT, day.day(), Map.of()))
                .toList();
    }
}
