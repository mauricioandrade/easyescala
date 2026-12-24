package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ShiftStaffing;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;
import java.util.Map;

/**
 * Minimum number of people on each shift for the kind of day.
 */
public final class CoverageRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return ShiftStaffing.of(context).stream().filter(staffing -> staffing.missing() > 0)
                .map(CoverageRule::violation).toList();
    }

    private static Violation violation(ShiftStaffing staffing) {
        return Violation.advisory(RuleCode.COVERAGE, staffing.date(), Map.of(
                "shiftId", staffing.shiftId().toString(),
                "required", staffing.required(),
                "scheduled", staffing.scheduled().size(),
                "missing", staffing.missing()));
    }
}
