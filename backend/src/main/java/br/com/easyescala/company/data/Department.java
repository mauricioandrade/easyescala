package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    @Column(name = "establishment_id")
    private UUID establishmentId;
    private String name;
    @Column(name = "is_default")
    private boolean isDefault;
    @Column(name = "created_at")
    private Instant createdAt;

    protected Department() {
    }

    public Department(Establishment establishment, String name, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.companyId = establishment.getCompanyId();
        this.establishmentId = establishment.getId();
        this.name = name;
        this.isDefault = true;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstablishmentId() {
        return establishmentId;
    }

    public String getName() {
        return name;
    }

    public boolean isDefault() {
        return isDefault;
    }
}
