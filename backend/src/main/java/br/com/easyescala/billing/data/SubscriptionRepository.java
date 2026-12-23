package br.com.easyescala.billing.data;

import br.com.easyescala.billing.SubscriptionStatus;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findByCompanyId(UUID companyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Subscription s where s.companyId = :companyId")
    Optional<Subscription> lockByCompanyId(@Param("companyId") UUID companyId);

    List<Subscription> findByCompanyIdIn(Collection<UUID> companyIds);

    @Query("select s.companyId from Subscription s where s.status = :status")
    List<UUID> findCompanyIdsByStatus(SubscriptionStatus status);
}
