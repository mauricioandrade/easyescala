package br.com.easyescala.company.data;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EstablishmentRepository extends JpaRepository<Establishment, UUID> {

    Optional<Establishment> findByIdAndCompanyId(UUID id, UUID companyId);

    Page<Establishment> findByCompanyIdAndArchivedAtIsNull(UUID companyId, Pageable pageable);

    Page<Establishment> findByCompanyIdAndArchivedAtIsNotNull(UUID companyId, Pageable pageable);

    long countByCompanyIdAndArchivedAtIsNull(UUID companyId);

    @Query("""
            select count(e) > 0 from Establishment e
            where e.companyId = :companyId and lower(e.name) = lower(:name) and e.id <> :excludedId
            """)
    boolean isNameTaken(@Param("companyId") UUID companyId, @Param("name") String name,
            @Param("excludedId") UUID excludedId);
}
