package br.com.easyescala.company.data;

import br.com.easyescala.company.DepartmentView;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    String ACTIVE_VIEWS = """
            select new br.com.easyescala.company.DepartmentView(d.id, d.name, e.id, e.name)
            from Department d, Establishment e
            where e.id = d.establishmentId and d.companyId = :companyId
              and d.archivedAt is null and e.archivedAt is null
            """;

    @Query("""
            select new br.com.easyescala.company.DepartmentView(d.id, d.name, e.id, e.name)
            from Department d, Establishment e
            where e.id = d.establishmentId and d.companyId = :companyId and d.id in :ids
            """)
    List<DepartmentView> findViewsIn(@Param("companyId") UUID companyId, @Param("ids") Collection<UUID> ids);

    @Query(ACTIVE_VIEWS + " order by e.name, d.name")
    List<DepartmentView> findActiveViews(@Param("companyId") UUID companyId);

    @Query(ACTIVE_VIEWS + " and d.id in :ids order by e.name, d.name")
    List<DepartmentView> findActiveViewsIn(@Param("companyId") UUID companyId, @Param("ids") Collection<UUID> ids);

    Optional<Department> findByIdAndCompanyId(UUID id, UUID companyId);

    List<Department> findByEstablishmentIdInOrderByName(Collection<UUID> establishmentIds);

    List<Department> findByEstablishmentIdAndArchivedAtIsNull(UUID establishmentId);

    long countByCompanyIdAndArchivedAtIsNull(UUID companyId);

    @Query("""
            select count(d) > 0 from Department d
            where d.establishmentId = :establishmentId and lower(d.name) = lower(:name) and d.id <> :excludedId
            """)
    boolean isNameTaken(@Param("establishmentId") UUID establishmentId, @Param("name") String name,
            @Param("excludedId") UUID excludedId);
}
