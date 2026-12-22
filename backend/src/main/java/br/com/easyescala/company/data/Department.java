package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "departments")
public class Department extends ArchivableEntity {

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
    @Version
    private long version;

    protected Department() {
    }

    public Department(Establishment establishment, String name, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.companyId = establishment.getCompanyId();
        this.establishmentId = establishment.getId();
        this.createdAt = createdAt;
        rename(name);
    }

    public static Department createDefault(Establishment establishment, String name, Instant createdAt) {
        var department = new Department(establishment, name, createdAt);
        department.isDefault = true;
        return department;
    }

    public void rename(String newName) {
        this.name = newName.strip();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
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

    public long getVersion() {
        return version;
    }
}
