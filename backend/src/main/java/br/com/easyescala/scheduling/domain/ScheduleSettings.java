package br.com.easyescala.scheduling.domain;

import java.time.DayOfWeek;
import java.util.Objects;

/**
 * Company settings of the schedule: the day the schedule week starts and whether it is a commerce company.
 * Version 0 means the company never saved them.
 */
public record ScheduleSettings(DayOfWeek weekStart, boolean commerce, long version) {

    public static final ScheduleSettings DEFAULT = new ScheduleSettings(DayOfWeek.MONDAY, false, 0);

    public ScheduleSettings {
        Objects.requireNonNull(weekStart, "weekStart is required");
    }
}
