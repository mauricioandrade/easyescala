package br.com.easyescala.identity.data;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    Page<Invitation> findByCompanyId(UUID companyId, Pageable pageable);

    java.util.List<Invitation> findByCompanyIdAndInvitedByAndStatus(UUID companyId, UUID invitedBy,
            InvitationStatus status);

    Page<Invitation> findByCompanyIdAndStatus(UUID companyId, InvitationStatus status, Pageable pageable);

    @Query("""
            select i from Invitation i
            where i.companyId = :companyId
              and i.status = br.com.easyescala.identity.data.InvitationStatus.PENDING
              and (i.tokenExpiresAt is null or i.tokenExpiresAt > :now)
            """)
    Page<Invitation> findPending(UUID companyId, Instant now, Pageable pageable);

    @Query("""
            select i from Invitation i
            where i.companyId = :companyId
              and (i.status = br.com.easyescala.identity.data.InvitationStatus.EXPIRED
                   or (i.status = br.com.easyescala.identity.data.InvitationStatus.PENDING
                       and i.tokenExpiresAt <= :now))
            """)
    Page<Invitation> findExpired(UUID companyId, Instant now, Pageable pageable);
}
