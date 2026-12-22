package br.com.easyescala.company.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "labor_policies")
public class LaborPolicy {

    @Id
    private UUID id;
    @Column(name = "valid_from")
    private LocalDate validFrom;
    @Column(name = "valid_to")
    private LocalDate validTo;
    @Column(name = "weekly_hours_limit")
    private BigDecimal weeklyHoursLimit;
    @Column(name = "legal_source")
    private String legalSource;

    protected LaborPolicy() {
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public BigDecimal getWeeklyHoursLimit() {
        return weeklyHoursLimit;
    }

    public String getLegalSource() {
        return legalSource;
    }
}
