package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.KnownWarning;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;

/**
 * Runs every rule and marks as known the legal warnings covered by an active known warning.
 */
public final class RuleEngine {

    private final List<ScheduleRule> rules;

    public RuleEngine(List<ScheduleRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<Violation> validate(ScheduleContext context) {
        return rules.stream()
                .flatMap(rule -> rule.check(context).stream())
                .map(violation -> isKnown(violation, context.knownWarnings()) ? violation.asKnown() : violation)
                .toList();
    }

    private static boolean isKnown(Violation violation, List<KnownWarning> knownWarnings) {
        return knownWarnings.stream().anyMatch(known -> known.covers(violation));
    }
}
