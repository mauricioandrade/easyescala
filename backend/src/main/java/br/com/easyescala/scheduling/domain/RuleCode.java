package br.com.easyescala.scheduling.domain;

import java.util.EnumSet;
import java.util.Set;

public enum RuleCode {
    SHIFT_OVERLAP,
    OUTSIDE_EMPLOYMENT,
    WORK_ON_ABSENCE,
    INTER_SHIFT_REST,
    CONSECUTIVE_WORK_DAYS,
    DAILY_HOURS,
    WEEKLY_REST,
    WEEKLY_HOURS,
    MONTHLY_AVERAGE,
    INTRA_SHIFT_BREAK,
    SUNDAY_OFF,
    HOLIDAY_COMPENSATION,
    COVERAGE,
    BREAK_COVERAGE;

    private static final Set<RuleCode> NOT_FROM_THE_LAW = EnumSet.of(SHIFT_OVERLAP, OUTSIDE_EMPLOYMENT,
            WORK_ON_ABSENCE, COVERAGE, BREAK_COVERAGE);

    /**
     * Whether the rule comes from the law, so the company may accept a recurring warning of it.
     */
    public boolean isLegalWarning() {
        return !NOT_FROM_THE_LAW.contains(this);
    }
}
