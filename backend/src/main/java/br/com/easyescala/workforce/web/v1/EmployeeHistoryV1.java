package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.service.EmployeeDetails;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EmployeeHistoryV1(List<AssignmentV1> assignments, List<EmploymentV1> employments) {

    static EmployeeHistoryV1 from(EmployeeDetails details) {
        var timeline = details.timeline();
        var assignments = timeline.postings().stream().map(posting -> new AssignmentV1(posting.id(),
                DepartmentRefV1.from(details.departments().get(posting.departmentId())), posting.startDate())).toList();
        var employments = timeline.employments().stream()
                .map(period -> new EmploymentV1(period.admissionDate(), period.dismissalDate())).toList();
        return new EmployeeHistoryV1(assignments, employments);
    }

    public record AssignmentV1(UUID id, DepartmentRefV1 department, LocalDate startDate) {
    }

    public record EmploymentV1(LocalDate admissionDate, LocalDate dismissalDate) {
    }
}
