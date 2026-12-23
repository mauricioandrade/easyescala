package br.com.easyescala.scheduling.domain;

/**
 * What an employee has on a day of the schedule.
 */
public enum DayKind {
    UNSET,
    WORK,
    REST,
    HOLIDAY_OFF,
    VACATION,
    MEDICAL_LEAVE,
    OTHER_LEAVE;

    public boolean isAbsence() {
        return this == VACATION || this == MEDICAL_LEAVE || this == OTHER_LEAVE;
    }

    public boolean isDayOff() {
        return this == REST || this == HOLIDAY_OFF;
    }
}
