package br.com.easyescala.workforce.data;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartmentAssignmentRepository extends JpaRepository<DepartmentAssignment, UUID> {

    List<DepartmentAssignment> findByEmployeeIdInAndCancelledAtIsNullOrderByStartDate(Collection<UUID> employeeIds);

    @Query("""
            select distinct a.employeeId from DepartmentAssignment a
            where a.companyId = :companyId and a.departmentId = :departmentId
              and a.cancelledAt is null and a.startDate <= :until
            """)
    List<UUID> findEmployeeIdsPostedUntil(@Param("companyId") UUID companyId,
            @Param("departmentId") UUID departmentId, @Param("until") LocalDate until);
}
