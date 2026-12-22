package br.com.easyescala.identity.data;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ManagerScopeRepository extends JpaRepository<ManagerScope, ManagerScope.Key> {

    @Query("select s.departmentId from ManagerScope s where s.membershipId = :membershipId")
    List<UUID> findDepartmentIds(@Param("membershipId") UUID membershipId);

    @Query("select s.membershipId from ManagerScope s where s.departmentId = :departmentId")
    List<UUID> findMembershipIds(@Param("departmentId") UUID departmentId);

    @Modifying
    @Query("delete from ManagerScope s where s.departmentId = :departmentId")
    int deleteByDepartment(@Param("departmentId") UUID departmentId);

    List<ManagerScope> findByMembershipIdIn(Collection<UUID> membershipIds);

    @Modifying
    @Query("delete from ManagerScope s where s.membershipId = :membershipId and s.departmentId in :departmentIds")
    int deleteDepartments(@Param("membershipId") UUID membershipId,
            @Param("departmentIds") Collection<UUID> departmentIds);
}
