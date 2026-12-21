package br.com.easyescala.billing.data;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findByCompanyId(UUID companyId);

    @org.springframework.data.jpa.repository.Query("select s.companyId from Subscription s where s.status = :status")
    java.util.List<UUID> findCompanyIdsByStatus(br.com.easyescala.billing.SubscriptionStatus status);
}
