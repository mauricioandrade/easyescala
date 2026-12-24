package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.domain.MonthlySchedule;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.Violation;
import br.com.easyescala.scheduling.domain.holiday.HolidayBalance;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A schedule with everything needed to show it: staff, days, holidays, the violations found right now,
 * the name of who published it, null in a draft, and whether the department has a schedule of the month before.
 */
public record ScheduleView(MonthlySchedule schedule, ScheduleMonth month, ScheduleContext context,
        List<Violation> violations, Map<UUID, HolidayBalance> holidayBalances, String publisherName,
        boolean previousMonthScheduled) {

    public ScheduleView withSchedule(MonthlySchedule saved) {
        return new ScheduleView(saved, month, context, violations, holidayBalances, publisherName,
                previousMonthScheduled);
    }

    public ScheduleView withHolidayBalances(Map<UUID, HolidayBalance> balances) {
        return new ScheduleView(schedule, month, context, violations, balances, publisherName, previousMonthScheduled);
    }

    public ScheduleView withPublisherName(String name) {
        return new ScheduleView(schedule, month, context, violations, holidayBalances, name, previousMonthScheduled);
    }

    public ScheduleView withPreviousMonthScheduled(boolean scheduled) {
        return new ScheduleView(schedule, month, context, violations, holidayBalances, publisherName, scheduled);
    }
}
