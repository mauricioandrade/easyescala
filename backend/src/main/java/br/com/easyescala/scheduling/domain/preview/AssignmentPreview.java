package br.com.easyescala.scheduling.domain.preview;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.scheduling.domain.rule.RuleEngine;
import java.util.List;

/**
 * How the first weeks of a pattern would look for an employee, and the problems it brings.
 */
public record AssignmentPreview(List<DayAssignment> days, List<Violation> violations) {

    /**
     * Checks each month of the window. A problem that crosses the months is told once, with all its dates.
     */
    public static AssignmentPreview of(ScheduleContext context, PreviewWindow window, RuleEngine engine) {
        var found = window.months().stream().flatMap(month -> engine.validate(context.movedTo(month)).stream())
                .distinct().toList();
        var whole = found.stream().filter(violation -> found.stream().noneMatch(violation::isPartOf)).toList();
        return new AssignmentPreview(context.days(), whole);
    }
}
