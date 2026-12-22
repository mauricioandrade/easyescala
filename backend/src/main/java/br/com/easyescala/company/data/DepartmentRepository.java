package br.com.easyescala.company.data;

import br.com.easyescala.company.DepartmentView;
import java.util.Collection;
import java.util.List;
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

    @Query(ACTIVE_VIEWS + " order by e.name, d.name")
    List<DepartmentView> findActiveViews(@Param("companyId") UUID companyId);

    @Query(ACTIVE_VIEWS + " and d.id in :ids order by e.name, d.name")
    List<DepartmentView> findActiveViewsIn(@Param("companyId") UUID companyId, @Param("ids") Collection<UUID> ids);
}
