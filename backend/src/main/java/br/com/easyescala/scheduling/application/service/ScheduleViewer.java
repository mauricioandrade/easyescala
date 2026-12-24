package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.scheduling.domain.rule.RuleEngine;
import java.util.Comparator;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ScheduleViewer {

    private static final Comparator<Violation> MOST_SEVERE_FIRST = Comparator.comparing(Violation::severity)
            .thenComparing(violation -> violation.dates().getFirst())
            .thenComparing(Violation::code)
            .thenComparing(violation -> violation.key().value());

    private final ScheduleRepositoryPort schedules;
    private final ScheduleContextLoader contexts;
    private final RuleEngine ruleEngine;

    ScheduleViewer(ScheduleRepositoryPort schedules, ScheduleContextLoader contexts, RuleEngine ruleEngine) {
        this.schedules = schedules;
        this.contexts = contexts;
        this.ruleEngine = ruleEngine;
    }

    ScheduleView view(UUID companyId, ScheduleMonth month, MonthlySchedule schedule) {
        var days = month.staff().completeMonth(schedules.findDays(companyId, schedule.id()));
        var context = contexts.load(companyId, month, days);
        var violations = ruleEngine.validate(context).stream().sorted(MOST_SEVERE_FIRST).toList();
        return new ScheduleView(schedule, month, context, violations);
    }
}
