package br.com.easyescala.scheduling.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Minimum number of people on a shift for each kind of day.
 */
public record CoverageRequirement(UUID shiftId, int weekday, int saturday, int sunday, int holiday) {

    public CoverageRequirement {
        Objects.requireNonNull(shiftId, "shiftId is required");
        if (weekday < 0 || saturday < 0 || sunday < 0 || holiday < 0) {
            throw new ScheduleDataException("invalid-coverage", "requirements",
                    "A cobertura mínima não pode ser negativa.");
        }
    }

    public int minimumOn(DayType dayType) {
        return switch (dayType) {
            case WEEKDAY -> weekday;
            case SATURDAY -> saturday;
            case SUNDAY -> sunday;
            case HOLIDAY -> holiday;
        };
    }
}
