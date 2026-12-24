package br.com.easyescala.scheduling.domain.rule;

import br.com.easyescala.scheduling.domain.ScheduleContext;
import java.time.LocalDate;
import java.util.List;

final class WeeklyLimits {

    private WeeklyLimits() {
    }

    /**
     * Sum of the weekly limit in force on each date. Divided by the number of dates it is their average limit.
     */
    static long totalMinutes(ScheduleContext context, List<LocalDate> dates) {
        return dates.stream().mapToLong(date -> context.rulesOn(date).weeklyLimit().toMinutes()).sum();
    }
}
