package br.com.easyescala.workforce;

import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.Employee;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.service.EmployeeTimeline;
import br.com.easyescala.workforce.service.EmployeeTimelines;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Who is in a department on each day, for the schedule. Access outside the scope is treated as missing.
 */
@Service
@Transactional(readOnly = true)
public class EmployeeRoster {

    private final DepartmentAssignmentRepository assignments;
    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;

    EmployeeRoster(DepartmentAssignmentRepository assignments, EmployeeRepository employees,
            EmployeeTimelines timelines) {
        this.assignments = assignments;
        this.employees = employees;
        this.timelines = timelines;
    }

    /**
     * Employees with at least one day in the department within the period, sorted by name.
     *
     * @throws NotFoundException when the scope cannot access the department
     */
    public List<RosterEntry> forDepartment(AccessScope scope, UUID departmentId, Period period) {
        if (!scope.canAccessDepartment(departmentId)) {
            throw new NotFoundException();
        }
        var ids = assignments.findEmployeeIdsPostedUntil(scope.requireCompanyId(), departmentId, period.to());
        var byId = employees.findAllById(ids).stream().collect(Collectors.toMap(Employee::getId, Function.identity()));
        return timelines.of(ids).entrySet().stream()
                .map(entry -> toEntry(byId.get(entry.getKey()), daysIn(entry.getValue(), departmentId, period)))
                .filter(entry -> !entry.days().isEmpty())
                .sorted(Comparator.comparing(RosterEntry::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * The employee, if the scope can change their schedule (their current department is in the scope).
     */
    public Optional<RosterEmployee> findWritable(AccessScope scope, UUID employeeId) {
        return find(() -> timelines.requireWritable(scope, employeeId));
    }

    /**
     * The employee, if the scope can see them.
     */
    public Optional<RosterEmployee> findReadable(AccessScope scope, UUID employeeId) {
        return find(() -> timelines.requireReadable(scope, employeeId));
    }

    private static Optional<RosterEmployee> find(Supplier<ScopedEmployee> lookup) {
        try {
            var scoped = lookup.get();
            return Optional.of(new RosterEmployee(scoped.employee().getId(), scoped.employee().data().name(),
                    scoped.timeline().currentPosting().departmentId()));
        } catch (NotFoundException missing) {
            return Optional.empty();
        }
    }

    private static List<LocalDate> daysIn(EmployeeTimeline timeline, UUID departmentId, Period period) {
        return period.from().datesUntil(period.to().plusDays(1))
                .filter(timeline::isActiveOn)
                .filter(day -> timeline.departmentOn(day).filter(departmentId::equals).isPresent())
                .toList();
    }

    private static RosterEntry toEntry(Employee employee, List<LocalDate> days) {
        var data = employee.data();
        return new RosterEntry(employee.getId(), data.name(), data.jobTitle(), days);
    }

    /**
     * An inclusive date range.
     */
    public record Period(LocalDate from, LocalDate to) {
    }
}
