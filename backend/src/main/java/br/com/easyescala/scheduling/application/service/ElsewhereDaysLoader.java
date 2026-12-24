package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.EmployeesPeriod;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.ElsewhereDays;
import br.com.easyescala.scheduling.domain.ScheduleMonth;
import br.com.easyescala.scheduling.domain.StaffMember;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class ElsewhereDaysLoader {

    private final ScheduleRepositoryPort schedules;
    private final RosterPort roster;

    ElsewhereDaysLoader(ScheduleRepositoryPort schedules, RosterPort roster) {
        this.schedules = schedules;
        this.roster = roster;
    }

    ElsewhereDays load(UUID companyId, ScheduleMonth month) {
        var firstOfNextMonth = month.month().plusMonths(1).atDay(1);
        var nextMonth = schedules.findDaysOf(companyId,
                new EmployeesPeriod(month.staff().employeeIds(), firstOfNextMonth, firstOfNextMonth));
        return new ElsewhereDays(posted(otherDepartments(companyId, month)), posted(nextMonth));
    }

    private List<ScheduledDay> otherDepartments(UUID companyId, ScheduleMonth month) {
        var partOfTheMonth = month.staff().members().stream()
                .filter(member -> member.daysIn(month.month()).size() < month.month().lengthOfMonth())
                .map(StaffMember::employeeId).toList();
        var period = new EmployeesPeriod(partOfTheMonth, month.month().atDay(1), month.month().atEndOfMonth());
        return schedules.findDaysOf(companyId, period).stream()
                .filter(day -> !day.departmentId().equals(month.department().id())).toList();
    }

    private List<DayAssignment> posted(List<ScheduledDay> days) {
        return days.isEmpty() ? List.of() : roster.keepPosted(days).stream().map(ScheduledDay::assignment).toList();
    }
}
