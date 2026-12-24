package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.UserPort;
import br.com.easyescala.scheduling.application.service.DayEditor.Draft;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.MonthlySchedule.Publication;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.scheduling.domain.rule.RuleEngine;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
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
    private final HolidayBalances balances;
    private final UserPort users;

    ScheduleViewer(ScheduleRepositoryPort schedules, ScheduleContextLoader contexts, RuleEngine ruleEngine,
            HolidayBalances balances, UserPort users) {
        this.schedules = schedules;
        this.contexts = contexts;
        this.ruleEngine = ruleEngine;
        this.balances = balances;
        this.users = users;
    }

    ScheduleView view(UUID companyId, ScheduleMonth month, MonthlySchedule schedule) {
        var days = month.staff().completeMonth(schedules.findDays(companyId, schedule.id()));
        var view = check(schedule, month, contexts.load(companyId, month, days));
        return withPublisher(withBalances(companyId, withPreviousMonth(companyId, view)));
    }

    /**
     * The view with the holiday balances of the saved days.
     */
    ScheduleView withBalances(UUID companyId, ScheduleView view) {
        return view.withHolidayBalances(balances.of(companyId, view.month().staff().employeeIds()));
    }

    /**
     * The view with the name of who published the schedule, if it is published.
     */
    ScheduleView withPublisher(ScheduleView view) {
        return Optional.ofNullable(view.schedule().publication()).map(Publication::by).flatMap(users::findName)
                .map(view::withPublisherName).orElse(view);
    }

    /**
     * How the draft would look with the edited days, which are not saved.
     */
    ScheduleView preview(Draft draft, MonthlySchedule schedule, List<DayAssignment> edited) {
        var editedByDay = edited.stream().collect(Collectors.toMap(DayAssignment::day, Function.identity()));
        var days = draft.days().stream().map(day -> editedByDay.getOrDefault(day.day(), day)).toList();
        var priorKinds = draft.days().stream().filter(day -> editedByDay.containsKey(day.day()))
                .collect(Collectors.toMap(DayAssignment::day, DayAssignment::kind));
        var context = contexts.load(draft.companyId(), draft.month(), days).withPriorKinds(priorKinds);
        return withPreviousMonth(draft.companyId(), check(schedule, draft.month(), context));
    }

    private ScheduleView withPreviousMonth(UUID companyId, ScheduleView view) {
        var schedule = view.schedule();
        return view.withPreviousMonthScheduled(schedules
                .findCurrent(companyId, schedule.departmentId(), schedule.month().minusMonths(1)).isPresent());
    }

    private ScheduleView check(MonthlySchedule schedule, ScheduleMonth month, ScheduleContext context) {
        var violations = ruleEngine.validate(context).stream().sorted(MOST_SEVERE_FIRST).toList();
        return new ScheduleView(schedule, month, context, violations, Map.of(), null, false);
    }
}
