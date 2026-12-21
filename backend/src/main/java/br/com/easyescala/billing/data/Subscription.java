package br.com.easyescala.billing.data;

import br.com.easyescala.billing.SubscriptionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    private String plan;
    @Column(name = "max_active_employees")
    private int maxActiveEmployees;
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;
    @Column(name = "trial_ends_on")
    private LocalDate trialEndsOn;
    private String notes;
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Version
    private long version;

    protected Subscription() {
    }

    public Subscription(UUID companyId, String plan, int maxActiveEmployees, LocalDate trialEndsOn, Instant now) {
        this.id = UUID.randomUUID();
        this.companyId = companyId;
        this.plan = plan;
        this.maxActiveEmployees = maxActiveEmployees;
        this.status = SubscriptionStatus.TRIAL;
        this.trialEndsOn = trialEndsOn;
        this.updatedAt = now;
    }

    public void changePlan(String newPlan) {
        this.plan = newPlan;
    }

    public void changeMaxActiveEmployees(int value) {
        this.maxActiveEmployees = value;
    }

    public void changeStatus(SubscriptionStatus newStatus) {
        this.status = newStatus;
    }

    public void changeTrialEndsOn(LocalDate date) {
        this.trialEndsOn = date;
    }

    public void touch(Instant now) {
        this.updatedAt = now;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getPlan() {
        return plan;
    }

    public int getMaxActiveEmployees() {
        return maxActiveEmployees;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public LocalDate getTrialEndsOn() {
        return trialEndsOn;
    }

    public long getVersion() {
        return version;
    }
}
