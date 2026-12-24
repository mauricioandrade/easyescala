package br.com.easyescala.workforce;

import br.com.easyescala.workforce.service.EmployeeTimelines;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Where employees were on given days, for calculations that go beyond one department.
 */
@Service
@Transactional(readOnly = true)
public class EmployeePostings {

    private final EmployeeTimelines timelines;

    EmployeePostings(EmployeeTimelines timelines) {
        this.timelines = timelines;
    }

    /**
     * The days on which the employee was really in the department, with an active employment. The caller must have
     * checked that the employees belong to the company in the access scope.
     */
    public Set<RosterDay> keepPosted(Collection<RosterDay> days) {
        var byEmployee = timelines.of(days.stream().map(RosterDay::employeeId).collect(Collectors.toSet()));
        return days.stream().filter(day -> byEmployee.containsKey(day.employeeId()))
                .filter(day -> byEmployee.get(day.employeeId()).isIn(day.departmentId(), day.date()))
                .collect(Collectors.toSet());
    }
}
