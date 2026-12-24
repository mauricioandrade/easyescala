package br.com.easyescala.company.data;

import br.com.easyescala.company.HolidayScope;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "establishment_holidays")
public class EstablishmentHoliday {

    @Id
    private UUID id;
    private UUID companyId;
    private UUID establishmentId;
    private LocalDate date;
    private String name;
    @Enumerated(EnumType.STRING)
    private HolidayScope scope;
    private UUID createdBy;
    private Instant createdAt;

    protected EstablishmentHoliday() {
    }

    public EstablishmentHoliday(Establishment establishment, LocalHoliday holiday, Creation creation) {
        this.id = UUID.randomUUID();
        this.companyId = establishment.getCompanyId();
        this.establishmentId = establishment.getId();
        this.date = holiday.date();
        this.name = holiday.name().strip();
        this.scope = holiday.scope();
        this.createdBy = creation.by();
        this.createdAt = creation.at();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getName() {
        return name;
    }

    public HolidayScope getScope() {
        return scope;
    }

    /**
     * A state or municipal holiday to be added to an establishment.
     */
    public record LocalHoliday(LocalDate date, String name, HolidayScope scope) {
    }

    /**
     * Who added the holiday and when.
     */
    public record Creation(UUID by, Instant at) {
    }
}
