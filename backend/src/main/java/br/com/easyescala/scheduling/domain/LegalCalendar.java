package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

/**
 * Holidays of the establishment and the rules in force on each date of the context.
 */
public record LegalCalendar(Set<LocalDate> holidays, Map<LocalDate, EffectiveRules> rules) {

    public LegalCalendar {
        holidays = Set.copyOf(holidays);
        rules = Map.copyOf(rules);
    }

    public EffectiveRules rulesOn(LocalDate date) {
        var effective = rules.get(date);
        if (effective == null) {
            throw new IllegalStateException("No rules resolved for " + date);
        }
        return effective;
    }

    public boolean isHoliday(LocalDate date) {
        return holidays.contains(date);
    }

    public DayType dayType(LocalDate date) {
        return DayType.of(date, holidays);
    }
}
