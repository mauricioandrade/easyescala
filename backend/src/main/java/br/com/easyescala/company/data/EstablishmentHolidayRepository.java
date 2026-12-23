package br.com.easyescala.company.data;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstablishmentHolidayRepository extends JpaRepository<EstablishmentHoliday, UUID> {

    List<EstablishmentHoliday> findByEstablishmentIdAndDateBetween(UUID establishmentId, LocalDate from,
            LocalDate to);

    boolean existsByEstablishmentIdAndDate(UUID establishmentId, LocalDate date);

    Optional<EstablishmentHoliday> findByIdAndCompanyId(UUID id, UUID companyId);
}
