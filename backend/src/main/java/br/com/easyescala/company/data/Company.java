package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    private UUID id;
    private String cnpj;
    @Column(name = "legal_name")
    private String legalName;
    @Column(name = "trade_name")
    private String tradeName;
    private String state;
    private String city;
    @Column(name = "created_at")
    private Instant createdAt;
    @Version
    private long version;

    protected Company() {
    }

    public Company(CompanyData data, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.cnpj = data.cnpj();
        this.legalName = data.legalName();
        this.tradeName = data.tradeName();
        this.state = data.state();
        this.city = data.city();
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getLegalName() {
        return legalName;
    }

    public String getTradeName() {
        return tradeName;
    }

    public String getState() {
        return state;
    }

    public String getCity() {
        return city;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public record CompanyData(String cnpj, String legalName, String tradeName, String state, String city) {
    }
}
