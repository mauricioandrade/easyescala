package br.com.easyescala.scheduling.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

/**
 * What does not depend on the saved days of a month: department, staff, legal calendar and holiday names.
 */
public record ScheduleMonth(DepartmentRef department, MonthStaff staff, LegalCalendar calendar,
        Map<LocalDate, String> holidayNames) {

    public ScheduleMonth {
        holidayNames = Map.copyOf(holidayNames);
    }

    public YearMonth month() {
        return staff.month();
    }
}
