package br.com.easyescala.scheduling.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Collection;

/**
 * Planned hours (never clocked hours): worked time is the segments minus the break; night time is the part of
 * the segments inside the night period, also given in reduced night hours.
 */
public final class PlannedHours {

    private static final long SECONDS_PER_HOUR = Duration.ofHours(1).toSeconds();

    private PlannedHours() {
    }

    public static Duration worked(DayAssignment day) {
        if (!day.isWork()) {
            return Duration.ZERO;
        }
        var total = day.segments().stream().map(WorkSegment::length).reduce(Duration.ZERO, Duration::plus);
        var worked = total.minus(day.breakTime().length());
        return worked.isNegative() ? Duration.ZERO : worked;
    }

    public static Duration worked(Collection<DayAssignment> days) {
        return days.stream().map(PlannedHours::worked).reduce(Duration.ZERO, Duration::plus);
    }

    public static Duration night(DayAssignment day, EffectiveRules.Night night) {
        return day.segments().stream().map(segment -> night(segment, night)).reduce(Duration.ZERO, Duration::plus);
    }

    public static Duration reducedNight(Duration clockNight, EffectiveRules.Night night) {
        return Duration.ofSeconds(clockNight.toSeconds() * SECONDS_PER_HOUR / night.reducedHour().toSeconds());
    }

    public static LocalDate weekStartOf(LocalDate date, DayOfWeek weekStart) {
        return date.with(TemporalAdjusters.previousOrSame(weekStart));
    }

    private static Duration night(WorkSegment segment, EffectiveRules.Night night) {
        var crossesMidnight = !night.end().isAfter(night.start());
        var total = Duration.ZERO;
        for (var day = segment.start().toLocalDate().minusDays(1); !day.isAfter(segment.end().toLocalDate());
                day = day.plusDays(1)) {
            var from = day.atTime(night.start());
            var to = crossesMidnight ? day.plusDays(1).atTime(night.end()) : day.atTime(night.end());
            total = total.plus(segment.overlapWith(from, to));
        }
        return total;
    }
}
