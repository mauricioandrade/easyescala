package br.com.easyescala.workforce.service;

import java.time.LocalDate;

final class EmploymentRules {

    private EmploymentRules() {
    }

    static void ensureCanDismiss(EmployeeTimeline timeline, LocalDate dismissalDate) {
        if (timeline.lastEmployment().dismissalDate() != null) {
            throw EmploymentErrors.alreadyDismissed();
        }
        if (dismissalDate.isBefore(timeline.lastEmployment().admissionDate())) {
            throw EmploymentErrors.dismissalBeforeAdmission();
        }
    }

    static void ensureCanCancelDismissal(EmployeeTimeline timeline) {
        var dismissal = timeline.lastEmployment().dismissalDate();
        if (dismissal != null && dismissal.isBefore(timeline.today())) {
            throw EmploymentErrors.dismissalAlreadyEffective();
        }
    }

    static void ensureCanReadmit(EmployeeTimeline timeline, LocalDate admissionDate) {
        if (timeline.status() != EmployeeStatus.DISMISSED) {
            throw EmploymentErrors.notDismissed();
        }
        if (!admissionDate.isAfter(timeline.lastEmployment().dismissalDate())) {
            throw EmploymentErrors.admissionBeforeLastDismissal();
        }
    }
}
