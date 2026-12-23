package br.com.easyescala.workforce.service;

import br.com.easyescala.identity.EmployeeAccess;
import br.com.easyescala.workforce.data.EmployeeRepository;
import br.com.easyescala.workforce.data.EmploymentChange;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class EmploymentAccessProcessor {

    private final EmployeeRepository employees;
    private final EmployeeTimelines timelines;
    private final EmployeeAccess access;

    EmploymentAccessProcessor(EmployeeRepository employees, EmployeeTimelines timelines, EmployeeAccess access) {
        this.employees = employees;
        this.timelines = timelines;
        this.access = access;
    }

    @Transactional
    void revokeIfGone(EmploymentChange change) {
        if (!isActiveToday(change)) {
            employees.findById(change.employeeId()).map(AccessTargets::of).ifPresent(access::revoke);
        }
    }

    @Transactional
    void restoreIfBack(EmploymentChange change) {
        if (isActiveToday(change)) {
            employees.findById(change.employeeId()).map(AccessTargets::of).ifPresent(access::restore);
        }
    }

    private boolean isActiveToday(EmploymentChange change) {
        var timeline = timelines.of(change.employeeId());
        return timeline != null && timeline.isActiveOn(timeline.today());
    }
}
