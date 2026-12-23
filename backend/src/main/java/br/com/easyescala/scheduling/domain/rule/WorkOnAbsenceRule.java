package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;

/**
 * A vacation, medical leave or other leave day cannot be turned directly into work: it becomes a day off first.
 */
public final class WorkOnAbsenceRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return context.monthDays().stream()
                .filter(DayAssignment::isWork)
                .filter(day -> context.priorKind(day.day()).filter(DayKind::isAbsence).isPresent())
                .map(day -> Violation.blocking(RuleCode.WORK_ON_ABSENCE, day.day(),
                        Map.of("absence", context.priorKind(day.day()).orElseThrow().name())))
                .toList();
    }
}
