package br.com.easyescala.company.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "national_holidays")
public class NationalHoliday {

    @Id
    private UUID id;
    private LocalDate date;
    private String name;

    protected NationalHoliday() {
    }

    public LocalDate getDate() {
        return date;
    }

    public String getName() {
        return name;
    }
}
