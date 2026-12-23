package br.com.easyescala.scheduling.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A shift of the company. The version guards concurrent edits.
 */
public record Shift(UUID id, ShiftDefinition definition, Instant archivedAt, long version) {

    public Shift {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(definition, "definition is required");
    }

    public static Shift create(ShiftDefinition definition) {
        return new Shift(UUID.randomUUID(), definition, null, 0);
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public Shift redefine(ShiftDefinition newDefinition) {
        return new Shift(id, newDefinition, archivedAt, version);
    }

    public Shift archive(Instant now) {
        return new Shift(id, definition, now, version);
    }

    public Shift reactivate() {
        return new Shift(id, definition, null, version);
    }
}
