package br.com.easyescala.scheduling.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SchedulePatternJpaRepository extends JpaRepository<SchedulePatternEntity, UUID> {

    @Query("""
            select p from SchedulePatternEntity p where p.companyId = :companyId
              and ((:archived = true and p.archivedAt is not null) or (:archived = false and p.archivedAt is null))
            order by lower(p.name)
            """)
    List<SchedulePatternEntity> findByStatus(@Param("companyId") UUID companyId, @Param("archived") boolean archived);

    Optional<SchedulePatternEntity> findByIdAndCompanyId(UUID id, UUID companyId);

    List<SchedulePatternEntity> findByCompanyIdAndIdIn(UUID companyId, Collection<UUID> ids);

    @Query("""
            select count(p) > 0 from SchedulePatternEntity p
            where p.companyId = :companyId and lower(p.name) = lower(:name) and p.id <> :id
            """)
    boolean isNameTaken(@Param("companyId") UUID companyId, @Param("name") String name, @Param("id") UUID id);
}
