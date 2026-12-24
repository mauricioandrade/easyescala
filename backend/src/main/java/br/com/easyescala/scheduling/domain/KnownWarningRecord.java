package br.com.easyescala.scheduling.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A known warning with why, by whom and when it was accepted.
 */
public record KnownWarningRecord(KnownWarning warning, String reason, UUID createdBy, Instant createdAt) {

    public KnownWarningRecord {
        Objects.requireNonNull(warning, "warning is required");
        Objects.requireNonNull(reason, "reason is required");
    }
}
