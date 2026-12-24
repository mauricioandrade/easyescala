package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.AssignmentRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.HolidayPort;
import br.com.easyescala.scheduling.application.port.out.LaborRulesPort;
import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.application.port.out.RosterPort.Period;
import br.com.easyescala.scheduling.domain.DepartmentRef;
import br.com.easyescala.scheduling.domain.LegalCalendar;
import br.com.easyescala.scheduling.domain.MonthStaff;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.ScheduleContext;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.ScheduleWeek;
import br.com.easyescala.scheduling.domain.StaffMember;
import br.com.easyescala.shared.tenant.AccessScope;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class ScheduleMonthLoader {

    private static final int MAX_MONTHS_AWAY = 24;

    private final RosterPort roster;
    private final AssignmentRepositoryPort assignments;
    private final HolidayPort holidays;
    private final LaborRulesPort laborRules;
    private final Clock clock;

    ScheduleMonthLoader(RosterPort roster, AssignmentRepositoryPort assignments, HolidayPort holidays,
            LaborRulesPort laborRules, Clock clock) {
        this.roster = roster;
        this.assignments = assignments;
        this.holidays = holidays;
        this.laborRules = laborRules;
        this.clock = clock;
    }

    ScheduleMonth load(AccessScope scope, DepartmentRef department, YearMonth month) {
        if (Math.abs(ChronoUnit.MONTHS.between(YearMonth.now(clock), month)) > MAX_MONTHS_AWAY) {
            throw SchedulingErrors.monthOutOfRange(MAX_MONTHS_AWAY);
        }
        var period = new Period(historyStart(month.atDay(1)), month.atEndOfMonth());
        var names = holidays.holidaysBetween(department.establishmentId(), period.from(), period.to());
        var calendar = new LegalCalendar(names.keySet(), laborRules.rulesBetween(period.from(), period.to()));
        return new ScheduleMonth(department, staffOf(scope, department, period), calendar, names);
    }

    private MonthStaff staffOf(AccessScope scope, DepartmentRef department, Period period) {
        var members = roster.staffOf(scope, department.id(), period);
        var employeeIds = members.stream().map(StaffMember::employeeId).toList();
        var byEmployee = assignments.findByEmployees(scope.requireCompanyId(), employeeIds).stream()
                .collect(Collectors.groupingBy(PatternAssignment::employeeId));
        return new MonthStaff(YearMonth.from(period.to()), members, byEmployee);
    }

    private LocalDate historyStart(LocalDate firstDay) {
        var sundays = laborRules.rulesOn(firstDay).sundayOff();
        var weeks = Math.max(sundays.maxWeeksCommerce(), sundays.maxWeeksOther());
        return firstDay.minusDays(Math.max(ScheduleContext.PREVIOUS_DAYS, (long) weeks * ScheduleWeek.DAYS));
    }
}
