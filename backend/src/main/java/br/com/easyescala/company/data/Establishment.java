package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "establishments")
public class Establishment extends ArchivableEntity {

    @Id
    private UUID id;
    @Column(name = "company_id")
    private UUID companyId;
    private String name;
    private String state;
    private String city;
    @Column(name = "is_default")
    private boolean isDefault;
    @Column(name = "created_at")
    private Instant createdAt;
    @Version
    private long version;

    protected Establishment() {
    }

    public Establishment(UUID companyId, EstablishmentData data, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.companyId = companyId;
        this.createdAt = createdAt;
        update(data);
    }

    public static Establishment createDefault(UUID companyId, EstablishmentData data, Instant createdAt) {
        var establishment = new Establishment(companyId, data, createdAt);
        establishment.isDefault = true;
        return establishment;
    }

    public void update(EstablishmentData data) {
        this.name = data.name().strip();
        this.state = data.state().strip().toUpperCase();
        this.city = data.city().strip();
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

    public String getState() {
        return state;
    }

    public String getCity() {
        return city;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public long getVersion() {
        return version;
    }
}
