package br.com.easyescala.workforce.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    private String name;
    private String cpf;
    private String email;
    @Column(name = "job_title")
    private String jobTitle;
    @Column(name = "weekly_contract_minutes")
    private int weeklyContractMinutes;
    private boolean unhealthy;
    private boolean hypersufficient;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Version
    private long version;

    protected Employee() {
    }

    public Employee(UUID companyId, EmployeeData data, Instant now) {
        this.id = UUID.randomUUID();
        this.companyId = companyId;
        this.createdAt = now;
        update(data, now);
    }

    public void update(EmployeeData data, Instant now) {
        this.name = data.name().strip();
        this.cpf = data.cpf();
        this.email = data.email();
        this.jobTitle = data.jobTitle().strip();
        this.weeklyContractMinutes = data.weeklyContractMinutes();
        this.unhealthy = data.unhealthy();
        this.hypersufficient = data.hypersufficient();
        this.updatedAt = now;
    }

    public void linkUser(UUID user, Instant now) {
        this.userId = user;
        this.updatedAt = now;
    }

    public EmployeeData data() {
        return new EmployeeData(name, cpf, email, jobTitle, weeklyContractMinutes, unhealthy, hypersufficient);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public UUID getUserId() {
        return userId;
    }

    public long getVersion() {
        return version;
    }
}
