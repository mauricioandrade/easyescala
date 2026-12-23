package br.com.easyescala.scheduling.adapter.out.persistence;

import java.time.LocalTime;

final class MinuteOfDay {

    private static final int SECONDS_PER_MINUTE = 60;

    private MinuteOfDay() {
    }

    static int of(LocalTime time) {
        return time.toSecondOfDay() / SECONDS_PER_MINUTE;
    }

    static LocalTime toTime(int minuteOfDay) {
        return LocalTime.MIN.plusMinutes(minuteOfDay);
    }
}
