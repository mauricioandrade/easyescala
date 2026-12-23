package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.ScheduleSettings;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;

record ScheduleSettingsV1(@NotNull DayOfWeek weekStart, @NotNull Boolean commerce) {

    static ScheduleSettingsV1 from(ScheduleSettings settings) {
        return new ScheduleSettingsV1(settings.weekStart(), settings.commerce());
    }

    ScheduleSettings toSettings(long expectedVersion) {
        return new ScheduleSettings(weekStart, commerce, expectedVersion);
    }
}
