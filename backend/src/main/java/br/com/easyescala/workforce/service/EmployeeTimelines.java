package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.Employee;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EmployeeTimelines {

    private final EmployeeRepository employees;
    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final Clock clock;

    EmployeeTimelines(EmployeeRepository employees, EmploymentRepository employments,
            DepartmentAssignmentRepository assignments, Clock clock) {
        this.employees = employees;
        this.employments = employments;
        this.assignments = assignments;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Map<UUID, EmployeeTimeline> of(Collection<UUID> employeeIds) {
        var periods = employments.findByEmployeeIdInOrderByAdmissionDate(employeeIds).stream()
                .collect(Collectors.groupingBy(employment -> employment.getEmployeeId(), Collectors.mapping(
                        employment -> new EmploymentPeriod(employment.getAdmissionDate(),
                                employment.getDismissalDate()), Collectors.toList())));
        var postings = assignments.findByEmployeeIdInAndCancelledAtIsNullOrderByStartDate(employeeIds).stream()
                .collect(Collectors.groupingBy(assignment -> assignment.getEmployeeId(), Collectors.mapping(
                        assignment -> new Posting(assignment.getId(), assignment.getDepartmentId(),
                                assignment.getStartDate()), Collectors.toList())));
        var today = today();
        return periods.keySet().stream().filter(postings::containsKey).collect(Collectors.toMap(id -> id,
                id -> new EmployeeTimeline(periods.get(id), postings.get(id), today)));
    }

    public EmployeeTimeline of(UUID employeeId) {
        return of(List.of(employeeId)).get(employeeId);
    }

    public ScopedEmployee requireReadable(AccessScope scope, UUID employeeId) {
        var employee = employees.findByIdAndCompanyId(employeeId, scope.requireCompanyId())
                .orElseThrow(NotFoundException::new);
        var timeline = of(employeeId);
        if (timeline == null || !timeline.isReadableBy(scope)) {
            throw new NotFoundException();
        }
        return new ScopedEmployee(employee, timeline);
    }

    public ScopedEmployee requireWritable(AccessScope scope, UUID employeeId) {
        var scoped = requireReadable(scope, employeeId);
        if (!scoped.timeline().isWritableBy(scope)) {
            throw new NotFoundException();
        }
        return scoped;
    }

    public record ScopedEmployee(Employee employee, EmployeeTimeline timeline) {
    }
}
