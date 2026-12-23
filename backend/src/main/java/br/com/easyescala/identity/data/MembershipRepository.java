package br.com.easyescala.identity.data;

import br.com.easyescala.shared.tenant.Role;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status);

    Optional<Membership> findByCompanyIdAndUserId(UUID companyId, UUID userId);

    List<Membership> findByCompanyIdAndUserIdIn(UUID companyId, Collection<UUID> userIds);

    Optional<Membership> findByCompanyIdAndUserIdAndStatus(UUID companyId, UUID userId, MembershipStatus status);

    Optional<Membership> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("""
            select m from Membership m
            where m.companyId = :companyId
              and (:role is null or m.role = :role)
              and (:status is null or m.status = :status)
            """)
    Page<Membership> search(UUID companyId, Role role, MembershipStatus status, Pageable pageable);

    @Query("""
            select m.userId from Membership m
            where m.companyId = :companyId
              and m.role = br.com.easyescala.shared.tenant.Role.COMPANY_ADMIN
              and m.status = br.com.easyescala.identity.data.MembershipStatus.ACTIVE
            """)
    List<UUID> findActiveAdminUserIds(UUID companyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select m from Membership m
            where m.companyId = :companyId
              and m.role = br.com.easyescala.shared.tenant.Role.COMPANY_ADMIN
              and m.status = br.com.easyescala.identity.data.MembershipStatus.ACTIVE
            """)
    List<Membership> lockActiveAdmins(UUID companyId);
}
