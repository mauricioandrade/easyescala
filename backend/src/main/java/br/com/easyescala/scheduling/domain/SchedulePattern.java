package br.com.easyescala.scheduling.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A schedule pattern of the company. The version guards concurrent edits.
 */
public record SchedulePattern(UUID id, PatternDefinition definition, Instant archivedAt, long version) {

    public SchedulePattern {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(definition, "definition is required");
    }

    public static SchedulePattern create(PatternDefinition definition) {
        return new SchedulePattern(UUID.randomUUID(), definition, null, 0);
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public SchedulePattern redefine(PatternDefinition newDefinition) {
        return new SchedulePattern(id, newDefinition, archivedAt, version);
    }

    public SchedulePattern archive(Instant now) {
        return new SchedulePattern(id, definition, now, version);
    }

    public SchedulePattern reactivate() {
        return new SchedulePattern(id, definition, null, version);
    }
}
