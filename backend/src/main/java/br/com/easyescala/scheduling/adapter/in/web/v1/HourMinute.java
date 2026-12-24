package br.com.easyescala.scheduling.adapter.in.web.v1;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

final class HourMinute {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private HourMinute() {
    }

    static String format(TemporalAccessor time) {
        return time == null ? null : FORMAT.format(time);
    }
}
