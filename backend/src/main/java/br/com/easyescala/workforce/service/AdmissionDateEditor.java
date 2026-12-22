package br.com.easyescala.workforce.service;

import br.com.easyescala.workforce.data.DepartmentAssignmentRepository;
import br.com.easyescala.workforce.data.EmploymentRepository;
import br.com.easyescala.workforce.service.EmployeeTimelines.ScopedEmployee;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
class AdmissionDateEditor {

    private final EmploymentRepository employments;
    private final DepartmentAssignmentRepository assignments;
    private final EmployeeLimit limit;

    AdmissionDateEditor(EmploymentRepository employments, DepartmentAssignmentRepository assignments,
            EmployeeLimit limit) {
        this.employments = employments;
        this.assignments = assignments;
        this.limit = limit;
    }

    boolean move(ScopedEmployee scoped, LocalDate newDate) {
        var timeline = scoped.timeline();
        var currentDate = timeline.lastEmployment().admissionDate();
        if (currentDate.equals(newDate)) {
            return false;
        }
        ensureValid(timeline, newDate);
        var employeeId = scoped.employee().getId();
        if (newDate.isBefore(currentDate)) {
            var candidate = new EmploymentPeriod(newDate, timeline.lastEmployment().dismissalDate());
            limit.ensureRoomFor(scoped.employee().getCompanyId(), candidate, employeeId);
        }
        employments.findFirstByEmployeeIdOrderByAdmissionDateDesc(employeeId).orElseThrow()
                .changeAdmissionDate(newDate);
        timeline.postings().stream().filter(posting -> posting.startDate().equals(currentDate)).findFirst()
                .flatMap(posting -> assignments.findById(posting.id()))
                .ifPresent(assignment -> assignment.moveStart(newDate));
        return true;
    }

    static void ensureValid(EmployeeTimeline timeline, LocalDate newDate) {
        var employments = timeline.employments();
        var current = timeline.lastEmployment();
        var afterDismissal = current.dismissalDate() != null && newDate.isAfter(current.dismissalDate());
        var beforePrevious = employments.size() > 1
                && !newDate.isAfter(employments.get(employments.size() - 2).dismissalDate());
        var afterTransfer = timeline.postings().stream().map(Posting::startDate)
                .anyMatch(start -> start.isAfter(current.admissionDate()) && !start.isAfter(newDate));
        if (afterDismissal || beforePrevious || afterTransfer) {
            throw EmployeeErrors.invalidAdmissionDate();
        }
    }
}
