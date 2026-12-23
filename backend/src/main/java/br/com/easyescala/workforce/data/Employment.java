package br.com.easyescala.workforce.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "employments")
public class Employment {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    @Column(name = "employee_id")
    private UUID employeeId;
    @Column(name = "admission_date")
    private LocalDate admissionDate;
    @Column(name = "dismissal_date")
    private LocalDate dismissalDate;
    @Column(name = "admitted_by")
    private UUID admittedBy;
    @Column(name = "admitted_at")
    private Instant admittedAt;
    @Column(name = "dismissed_by")
    private UUID dismissedBy;
    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    protected Employment() {
    }

    public Employment(Employee employee, LocalDate admissionDate, Actor admittedBy) {
        this.id = UUID.randomUUID();
        this.companyId = employee.getCompanyId();
        this.employeeId = employee.getId();
        this.admissionDate = admissionDate;
        this.admittedBy = admittedBy.userId();
        this.admittedAt = admittedBy.at();
    }

    public void dismiss(LocalDate date, Actor actor) {
        this.dismissalDate = date;
        this.dismissedBy = actor.userId();
        this.dismissedAt = actor.at();
    }

    public void cancelDismissal() {
        this.dismissalDate = null;
        this.dismissedBy = null;
        this.dismissedAt = null;
    }

    public void changeAdmissionDate(LocalDate date) {
        this.admissionDate = date;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public LocalDate getDismissalDate() {
        return dismissalDate;
    }
}
