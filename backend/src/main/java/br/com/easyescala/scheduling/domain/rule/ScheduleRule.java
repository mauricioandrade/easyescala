package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;

/**
 * One independent rule of the schedule. It sees the whole context and reports violations only for days of the month.
 */
public interface ScheduleRule {

    List<Violation> check(ScheduleContext context);
}
