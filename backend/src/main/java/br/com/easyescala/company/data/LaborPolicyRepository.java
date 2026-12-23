package br.com.easyescala.company.data;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LaborPolicyRepository extends JpaRepository<LaborPolicy, UUID> {

    @Query("""
            select p from LaborPolicy p
            where p.validFrom <= :date and (p.validTo is null or p.validTo >= :date)
            """)
    Optional<LaborPolicy> findInForceOn(@Param("date") LocalDate date);
}
