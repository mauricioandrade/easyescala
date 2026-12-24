package br.com.easyescala.company;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 * Legal parameters of the schedule rules in force on a date. Sources are keyed by rule code.
 */
public record LaborRuleParameters(Daily daily, Rest rest, Breaks breaks, Sunday sunday, Night night,
        boolean twelveByThirtySixHolidayCompensated, Map<String, String> ruleSources) {

    public LaborRuleParameters {
        ruleSources = Map.copyOf(ruleSources);
    }

    /**
     * Maximum hours of a work day with overtime, and the maximum in the 12x36.
     */
    public record Daily(Duration limit, Duration twelveByThirtySixLimit) {
    }

    /**
     * Rest between shifts, consecutive work days and weekly rest days.
     */
    public record Rest(Duration minInterShiftRest, int maxConsecutiveWorkDays, int minWeeklyRestDays) {
    }

    /**
     * Intra-shift break: above the long threshold the break must stay within [min, max];
     * from the short threshold up to the long one it must be at least the short minimum.
     */
    public record Breaks(Duration longShiftThreshold, Duration longBreakMin, Duration longBreakMax,
            Duration shortShiftThreshold, Duration shortBreakMin) {
    }

    /**
     * Maximum consecutive weeks without a Sunday off, for commerce and for other companies.
     */
    public record Sunday(int maxWeeksCommerce, int weeksOther) {
    }

    /**
     * Night period and the length of the reduced night hour.
     */
    public record Night(LocalTime start, LocalTime end, Duration reducedHour) {
    }
}
