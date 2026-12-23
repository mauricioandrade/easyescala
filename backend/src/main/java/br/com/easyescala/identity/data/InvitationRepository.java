package br.com.easyescala.identity.data;

import br.com.easyescala.shared.tenant.Role;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    Optional<Invitation> findByTokenHash(String tokenHash);

    @Query("""
            select i from Invitation i
            where i.companyId in :companyIds
              and i.createdAt = (select min(first.createdAt) from Invitation first where first.companyId = i.companyId)
            """)
    List<Invitation> findFirstOfCompanies(Collection<UUID> companyIds);

    Optional<Invitation> findByIdAndCompanyId(UUID id, UUID companyId);

    Optional<Invitation> findByCompanyIdAndEmailAndStatus(UUID companyId, String email, InvitationStatus status);

    List<Invitation> findByCompanyIdAndInvitedByAndStatus(UUID companyId, UUID invitedBy,
            InvitationStatus status);

    @Query("""
            select i from Invitation i
            where i.companyId = :companyId
              and (:role is null or i.role = :role)
              and (:status is null
                   or (:status = br.com.easyescala.identity.data.InvitationStatus.PENDING
                       and i.status = br.com.easyescala.identity.data.InvitationStatus.PENDING
                       and (i.tokenExpiresAt is null or i.tokenExpiresAt > :now))
                   or (:status = br.com.easyescala.identity.data.InvitationStatus.EXPIRED
                       and (i.status = br.com.easyescala.identity.data.InvitationStatus.EXPIRED
                            or (i.status = br.com.easyescala.identity.data.InvitationStatus.PENDING
                                and i.tokenExpiresAt <= :now)))
                   or (:status <> br.com.easyescala.identity.data.InvitationStatus.PENDING
                       and :status <> br.com.easyescala.identity.data.InvitationStatus.EXPIRED
                       and i.status = :status))
            """)
    Page<Invitation> search(UUID companyId, InvitationStatus status, Role role, Instant now, Pageable pageable);

    @Query(value = """
            SELECT * FROM invitations
            WHERE company_id = :companyId AND employee_id = :employeeId AND status = 'PENDING'
            """, nativeQuery = true)
    List<Invitation> findPendingForEmployee(@Param("companyId") UUID companyId,
            @Param("employeeId") UUID employeeId);

    @Query(value = """
            SELECT * FROM invitations
            WHERE company_id = :companyId AND employee_id IN (:employeeIds) AND status = 'PENDING'
            """, nativeQuery = true)
    List<Invitation> findPendingForEmployees(@Param("companyId") UUID companyId,
            @Param("employeeIds") Collection<UUID> employeeIds);

    @Modifying
    @Query(value = """
            UPDATE invitations SET department_ids = array_remove(department_ids, :departmentId)
            WHERE status = 'PENDING' AND :departmentId = ANY (department_ids)
            """, nativeQuery = true)
    int removeDepartmentFromPending(@Param("departmentId") UUID departmentId);
}
