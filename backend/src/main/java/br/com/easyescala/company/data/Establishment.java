package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "establishments")
public class Establishment {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    private String name;
    @Column(name = "is_default")
    private boolean isDefault;
    @Column(name = "created_at")
    private Instant createdAt;

    protected Establishment() {
    }

    public Establishment(UUID companyId, String name, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.companyId = companyId;
        this.name = name;
        this.isDefault = true;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getName() {
        return name;
    }

    public boolean isDefault() {
        return isDefault;
    }
}
