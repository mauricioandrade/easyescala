package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.Violation;
import java.util.List;

/**
 * An operation refused because of the violations it carries.
 */
public class ScheduleRefusedException extends RuntimeException {

    private final Reason reason;
    private final transient List<Violation> violations;

    public ScheduleRefusedException(Reason reason, List<Violation> violations) {
        super(reason.name());
        this.reason = reason;
        this.violations = List.copyOf(violations);
    }

    public Reason reason() {
        return reason;
    }

    public List<Violation> violations() {
        return violations;
    }

    public enum Reason {
        BLOCKING_VIOLATION,
        WARNINGS_NOT_ACKNOWLEDGED
    }
}
