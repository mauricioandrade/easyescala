package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.shared.tenant.AccessScope;
import java.util.Set;
import java.util.UUID;

/**
 * Generates the draft of a month from the patterns of the employees. After that the draft is the source of truth:
 * a new pattern only changes it when the employee is regenerated.
 */
public interface GenerateScheduleUseCase {

    ScheduleView generate(AccessScope scope, ScheduleRef schedule);

    /**
     * Replaces every day of the chosen employees, manual edits included. The others keep theirs.
     */
    ScheduleView regenerate(AccessScope scope, Regeneration request);

    record Regeneration(ScheduleRef schedule, long expectedVersion, Set<UUID> employeeIds) {
    }
}
