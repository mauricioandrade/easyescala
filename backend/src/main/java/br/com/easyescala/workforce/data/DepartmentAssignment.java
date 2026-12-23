package br.com.easyescala.workforce.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "department_assignments")
public class DepartmentAssignment {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    @Column(name = "employee_id")
    private UUID employeeId;
    @Column(name = "department_id")
    private UUID departmentId;
    @Column(name = "start_date")
    private LocalDate startDate;
    @Column(name = "created_by")
    private UUID createdBy;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "cancelled_at")
    private Instant cancelledAt;
    @Column(name = "cancelled_by")
    private UUID cancelledBy;

    protected DepartmentAssignment() {
    }

    public DepartmentAssignment(Employee employee, Placement placement, Actor createdBy) {
        this.id = UUID.randomUUID();
        this.companyId = employee.getCompanyId();
        this.employeeId = employee.getId();
        this.departmentId = placement.departmentId();
        this.startDate = placement.startDate();
        this.createdBy = createdBy.userId();
        this.createdAt = createdBy.at();
    }

    public void cancel(Actor actor) {
        this.cancelledAt = actor.at();
        this.cancelledBy = actor.userId();
    }

    public void moveStart(LocalDate date) {
        this.startDate = date;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getDepartmentId() {
        return departmentId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public boolean isCancelled() {
        return cancelledAt != null;
    }

    public record Placement(UUID departmentId, LocalDate startDate) {
    }
}
