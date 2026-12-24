package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ShiftStaffing;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Minimum number of people still working on a shift at each break time.
 */
public final class BreakCoverageRule implements ScheduleRule {

    @Override
    public List<Violation> check(ScheduleContext context) {
        return ShiftStaffing.of(context).stream()
                .flatMap(staffing -> staffing.breakTimes().stream()
                        .filter(time -> staffing.workingAt(time) < staffing.required())
                        .map(time -> violation(staffing, time)))
                .toList();
    }

    private static Violation violation(ShiftStaffing staffing, LocalDateTime time) {
        return Violation.advisory(RuleCode.BREAK_COVERAGE, staffing.date(), Map.of(
                "shiftId", staffing.shiftId().toString(),
                "time", time.toString(),
                "required", staffing.required(),
                "working", staffing.workingAt(time)));
    }
}
