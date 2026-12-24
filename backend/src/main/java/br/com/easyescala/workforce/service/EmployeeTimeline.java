package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.workforce.AwayReason;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public record EmployeeTimeline(List<EmploymentPeriod> employments, List<Posting> postings, LocalDate today) {

    public EmployeeTimeline {
        if (employments.isEmpty() || postings.isEmpty()) {
            throw new IllegalArgumentException("An employee needs at least one employment and one posting");
        }
        employments = employments.stream().sorted(Comparator.comparing(EmploymentPeriod::admissionDate)).toList();
        postings = postings.stream().sorted(Comparator.comparing(Posting::startDate)).toList();
    }

    public EmploymentPeriod lastEmployment() {
        return employments.getLast();
    }

    public EmployeeStatus status() {
        var last = lastEmployment();
        if (last.admissionDate().isAfter(today)) {
            return EmployeeStatus.FUTURE_ADMISSION;
        }
        return last.covers(today) ? EmployeeStatus.ACTIVE : EmployeeStatus.DISMISSED;
    }

    public Optional<LocalDate> scheduledDismissalDate() {
        return Optional.ofNullable(lastEmployment().dismissalDate()).filter(date -> !date.isBefore(today));
    }

    public Posting currentPosting() {
        return postings.stream().filter(posting -> !posting.startDate().isAfter(today))
                .reduce((first, second) -> second)
                .orElse(postings.getFirst());
    }

    public Optional<Posting> pendingPosting() {
        var current = currentPosting();
        return postings.stream()
                .filter(posting -> posting.startDate().isAfter(today))
                .filter(posting -> posting.startDate().isAfter(current.startDate()))
                .findFirst();
    }

    public Optional<UUID> departmentOn(LocalDate date) {
        return postings.stream().filter(posting -> !posting.startDate().isAfter(date))
                .reduce((first, second) -> second)
                .map(Posting::departmentId);
    }

    public boolean isActiveOn(LocalDate date) {
        return employments.stream().anyMatch(period -> period.covers(date));
    }

    public boolean isIn(UUID departmentId, LocalDate date) {
        return isActiveOn(date) && departmentOn(date).filter(departmentId::equals).isPresent();
    }

    /**
     * The dates on which the employee cannot work in the department, each with its reason.
     */
    public Map<LocalDate, AwayReason> awayDays(UUID departmentId, List<LocalDate> dates) {
        return dates.stream()
                .filter(date -> !isIn(departmentId, date))
                .collect(Collectors.toMap(date -> date, this::awayReasonOn));
    }

    private AwayReason awayReasonOn(LocalDate date) {
        if (isActiveOn(date)) {
            return AwayReason.OTHER_DEPARTMENT;
        }
        return date.isBefore(employments.getFirst().admissionDate()) ? AwayReason.BEFORE_ADMISSION
                : AwayReason.DISMISSED;
    }

    public boolean isWritableBy(AccessScope scope) {
        return scope.canAccessDepartment(currentPosting().departmentId());
    }

    public boolean isReadableBy(AccessScope scope) {
        return isWritableBy(scope)
                || pendingPosting().map(posting -> scope.canAccessDepartment(posting.departmentId())).orElse(false);
    }
}
