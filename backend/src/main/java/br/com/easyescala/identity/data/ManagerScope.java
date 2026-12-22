package br.com.easyescala.identity.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "manager_scopes")
@IdClass(ManagerScope.Key.class)
public class ManagerScope {

    @Id
    @Column(name = "membership_id")
    private UUID membershipId;
    @Id
    @Column(name = "department_id")
    private UUID departmentId;
    @Column(name = "company_id")
    private UUID companyId;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "created_by")
    private UUID createdBy;

    protected ManagerScope() {
    }

    public ManagerScope(Membership membership, UUID departmentId, Grant grant) {
        this.membershipId = membership.getId();
        this.companyId = membership.getCompanyId();
        this.departmentId = departmentId;
        this.createdAt = grant.at();
        this.createdBy = grant.by();
    }

    public UUID getMembershipId() {
        return membershipId;
    }

    public UUID getDepartmentId() {
        return departmentId;
    }

    public record Grant(UUID by, Instant at) {
    }

    public record Key(UUID membershipId, UUID departmentId) implements Serializable {

        public Key() {
            this(null, null);
        }
    }
}
