package br.com.easyescala.identity.data;

import br.com.easyescala.shared.tenant.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    @Column(name = "user_id")
    private UUID userId;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private MembershipStatus status;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "deactivated_at")
    private Instant deactivatedAt;
    @Column(name = "deactivated_by")
    private UUID deactivatedBy;

    protected Membership() {
    }

    public Membership(UUID companyId, UUID userId, Role role, Instant createdAt) {
        if (role == Role.PLATFORM_ADMIN) {
            throw new IllegalArgumentException("PLATFORM_ADMIN is a user flag, not a membership role");
        }
        this.id = UUID.randomUUID();
        this.companyId = companyId;
        this.userId = userId;
        this.role = role;
        this.status = MembershipStatus.ACTIVE;
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }

    public void deactivate(UUID by, Instant now) {
        this.status = MembershipStatus.INACTIVE;
        this.deactivatedBy = by;
        this.deactivatedAt = now;
    }

    public void reactivate() {
        this.status = MembershipStatus.ACTIVE;
        this.deactivatedBy = null;
        this.deactivatedAt = null;
    }

    public Instant getCreatedAt() {
        return createdAt;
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

    public Role getRole() {
        return role;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public Instant getDeactivatedAt() {
        return deactivatedAt;
    }

    public UUID getDeactivatedBy() {
        return deactivatedBy;
    }
}
