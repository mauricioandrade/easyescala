package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;

/**
 * A schedule with everything needed to show it: staff, days, holidays and the violations found right now.
 */
public record ScheduleView(MonthlySchedule schedule, ScheduleMonth month, ScheduleContext context,
        List<Violation> violations) {

    public ScheduleView withSchedule(MonthlySchedule saved) {
        return new ScheduleView(saved, month, context, violations);
    }
}
