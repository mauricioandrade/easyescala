package br.com.easyescala.scheduling.domain;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Map;

/**
 * The legal parameters in force on one date: the law or a stricter collective agreement.
 * Never built from constants: it comes from the labor policy with its validity.
 */
public record EffectiveRules(Duration weeklyLimit, Daily daily, Rest rest, Breaks breaks, SundayOff sundayOff,
        Night night, boolean twelveByThirtySixHolidayCompensated, Map<String, String> sources) {

    public EffectiveRules {
        sources = Map.copyOf(sources);
    }

    public String sourceOf(RuleCode code) {
        return sources.get(code.name());
    }

    /**
     * Maximum hours of a work day with overtime, and the maximum in the 12x36.
     */
    public record Daily(Duration limit, Duration twelveByThirtySixLimit) {
    }

    /**
     * Minimum rest between shifts, maximum consecutive work days and minimum rest days per week.
     */
    public record Rest(Duration minInterShiftRest, int maxConsecutiveWorkDays, int minWeeklyRestDays) {
    }

    /**
     * Above the long threshold the break stays within [longMin, longMax]; from the short threshold up to the long
     * one it is at least shortMin.
     */
    public record Breaks(Duration longThreshold, Duration longMin, Duration longMax, Duration shortThreshold,
            Duration shortMin) {
    }

    /**
     * Maximum consecutive weeks without a Sunday off, for commerce and for the other companies.
     */
    public record SundayOff(int maxWeeksCommerce, int maxWeeksOther) {
    }

    /**
     * Night period (it may cross midnight) and the length of the reduced night hour.
     */
    public record Night(LocalTime start, LocalTime end, Duration reducedHour) {
    }
}
