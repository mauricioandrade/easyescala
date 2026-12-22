package br.com.easyescala.billing;

import br.com.easyescala.billing.data.SubscriptionRepository;
import java.util.OptionalInt;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serializes admissions of a company against its plan limit.
 */
@Service
public class EmployeeLimitLock {

    private final SubscriptionRepository subscriptions;

    EmployeeLimitLock(SubscriptionRepository subscriptions) {
        this.subscriptions = subscriptions;
    }

    /**
     * Locks the company's subscription row until the caller's transaction ends.
     *
     * @return the plan's maximum of active employees, or empty when the company has no subscription
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public OptionalInt lockEmployeeLimit(UUID companyId) {
        return subscriptions.lockByCompanyId(companyId)
                .map(subscription -> OptionalInt.of(subscription.getMaxActiveEmployees()))
                .orElse(OptionalInt.empty());
    }
}
