package br.com.easyescala.workforce.service;

import java.time.LocalDate;

final class TransferRules {

    private TransferRules() {
    }

    static void ensureAllowed(EmployeeTimeline timeline, Transfer transfer) {
        var start = transfer.startDate();
        var current = timeline.currentPosting();
        var dismissal = timeline.lastEmployment().dismissalDate();
        if (timeline.status() == EmployeeStatus.DISMISSED || dismissal != null && start.isAfter(dismissal)) {
            throw TransferErrors.dismissed();
        }
        if (start.isBefore(timeline.today())) {
            throw TransferErrors.dateInPast();
        }
        if (start.isBefore(current.startDate())) {
            throw TransferErrors.beforeAdmission();
        }
        if (timeline.pendingPosting().isPresent()) {
            throw TransferErrors.pending();
        }
        if (current.departmentId().equals(transfer.departmentId())) {
            throw TransferErrors.sameDepartment();
        }
    }

    static boolean replacesCurrent(EmployeeTimeline timeline, LocalDate start) {
        return timeline.currentPosting().startDate().equals(start);
    }
}
