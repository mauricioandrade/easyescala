package br.com.easyescala.scheduling.domain;

import java.time.Instant;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

/**
 * The schedule of a department in a month. Its days are kept apart; the version guards concurrent edits of both.
 */
public record MonthlySchedule(UUID id, UUID departmentId, YearMonth month, ScheduleStatus status, int versionNumber,
        Publication publication, long version) {

    private static final int FIRST_VERSION_NUMBER = 1;

    public MonthlySchedule {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(departmentId, "departmentId is required");
        Objects.requireNonNull(month, "month is required");
        if ((status == ScheduleStatus.DRAFT) != (publication == null)) {
            throw new IllegalArgumentException("Only a draft has no publication");
        }
    }

    public static MonthlySchedule draft(UUID departmentId, YearMonth month) {
        return new MonthlySchedule(UUID.randomUUID(), departmentId, month, ScheduleStatus.DRAFT, FIRST_VERSION_NUMBER,
                null, 0);
    }

    public boolean isDraft() {
        return status == ScheduleStatus.DRAFT;
    }

    /**
     * The published schedule, with the version its draft had.
     */
    public MonthlySchedule publish(Publication newPublication) {
        return new MonthlySchedule(id, departmentId, month, ScheduleStatus.PUBLISHED, versionNumber, newPublication,
                version);
    }

    public MonthlySchedule withNextVersion() {
        return new MonthlySchedule(id, departmentId, month, status, versionNumber, publication, version + 1);
    }

    public record Publication(Instant at, UUID by) {
    }
}
