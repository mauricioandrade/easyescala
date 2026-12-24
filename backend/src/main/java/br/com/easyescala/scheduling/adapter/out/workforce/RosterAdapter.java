package br.com.easyescala.scheduling.adapter.out.workforce;

import br.com.easyescala.scheduling.application.port.out.RosterPort;
import br.com.easyescala.scheduling.application.port.out.ScheduleRepositoryPort.ScheduledDay;
import br.com.easyescala.scheduling.domain.LockReason;
import br.com.easyescala.scheduling.domain.StaffMember;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.AwayReason;
import br.com.easyescala.workforce.EmployeePostings;
import br.com.easyescala.workforce.EmployeeRoster;
import br.com.easyescala.workforce.RosterDay;
import br.com.easyescala.workforce.RosterEmployee;
import br.com.easyescala.workforce.RosterEntry;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class RosterAdapter implements RosterPort {

    private final EmployeeRoster roster;
    private final EmployeePostings postings;

    RosterAdapter(EmployeeRoster roster, EmployeePostings postings) {
        this.roster = roster;
        this.postings = postings;
    }

    @Override
    public boolean isReadable(AccessScope scope, UUID employeeId) {
        return roster.findReadable(scope, employeeId).isPresent();
    }

    @Override
    public boolean isWritable(AccessScope scope, UUID employeeId) {
        return roster.findWritable(scope, employeeId).isPresent();
    }

    @Override
    public Optional<UUID> findWritableDepartment(AccessScope scope, UUID employeeId) {
        return roster.findWritable(scope, employeeId).map(RosterEmployee::currentDepartmentId);
    }

    @Override
    public List<ScheduledDay> keepPosted(List<ScheduledDay> days) {
        var posted = postings.keepPosted(days.stream().map(RosterAdapter::toRosterDay).toList());
        return days.stream().filter(day -> posted.contains(toRosterDay(day))).toList();
    }

    @Override
    public List<StaffMember> staffOf(AccessScope scope, UUID departmentId, Period period) {
        return roster.forDepartment(scope, departmentId, new EmployeeRoster.Period(period.from(), period.to()))
                .stream().map(RosterAdapter::toMember).toList();
    }

    private static RosterDay toRosterDay(ScheduledDay day) {
        return new RosterDay(day.assignment().employeeId(), day.departmentId(), day.assignment().date());
    }

    private static StaffMember toMember(RosterEntry entry) {
        var locked = entry.awayDays().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, away -> toLockReason(away.getValue())));
        return new StaffMember(entry.employeeId(), entry.name(), entry.jobTitle(), entry.days(), locked);
    }

    private static LockReason toLockReason(AwayReason reason) {
        return switch (reason) {
            case BEFORE_ADMISSION -> LockReason.BEFORE_ADMISSION;
            case DISMISSED -> LockReason.DISMISSED;
            case OTHER_DEPARTMENT -> LockReason.OTHER_DEPARTMENT;
        };
    }
}
