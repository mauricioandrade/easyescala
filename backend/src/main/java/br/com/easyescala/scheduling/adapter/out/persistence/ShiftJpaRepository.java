package br.com.easyescala.scheduling.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShiftJpaRepository extends JpaRepository<ShiftEntity, UUID> {

    @Query("""
            select s from ShiftEntity s where s.companyId = :companyId
              and ((:archived = true and s.archivedAt is not null) or (:archived = false and s.archivedAt is null))
            order by s.code
            """)
    List<ShiftEntity> findByStatus(@Param("companyId") UUID companyId, @Param("archived") boolean archived);

    List<ShiftEntity> findByCompanyIdAndIdIn(UUID companyId, Collection<UUID> ids);

    Optional<ShiftEntity> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("""
            select count(s) > 0 from ShiftEntity s
            where s.companyId = :companyId and s.archivedAt is null and lower(s.code) = lower(:code) and s.id <> :id
            """)
    boolean isActiveCodeTaken(@Param("companyId") UUID companyId, @Param("code") String code, @Param("id") UUID id);
}
