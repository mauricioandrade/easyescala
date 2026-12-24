package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.Shift;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

record ShiftV1(UUID id, String code, String name, String start, String end, String sundayStart, String sundayEnd,
        int breakMinutes, List<String> breakSlots, boolean archived, long version) {

    private static final DateTimeFormatter HOURS_AND_MINUTES = DateTimeFormatter.ofPattern("HH:mm");

    static ShiftV1 from(Shift shift) {
        var definition = shift.definition();
        var regular = definition.regular();
        var sunday = definition.sundayAndHoliday();
        return new ShiftV1(shift.id(), definition.code(), definition.name(), format(regular.start()),
                format(regular.end()), sunday == null ? null : format(sunday.start()),
                sunday == null ? null : format(sunday.end()), (int) definition.breakDuration().toMinutes(),
                definition.breakSlots().starts().stream().map(ShiftV1::format).toList(), shift.isArchived(),
                shift.version());
    }

    private static String format(LocalTime time) {
        return time.format(HOURS_AND_MINUTES);
    }
}
