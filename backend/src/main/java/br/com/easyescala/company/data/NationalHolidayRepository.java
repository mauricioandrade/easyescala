package br.com.easyescala.company.data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NationalHolidayRepository extends JpaRepository<NationalHoliday, UUID> {

    List<NationalHoliday> findByDateBetween(LocalDate from, LocalDate to);

    boolean existsByDate(LocalDate date);
}
