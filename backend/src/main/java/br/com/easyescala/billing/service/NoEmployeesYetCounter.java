package br.com.easyescala.billing.service;

import br.com.easyescala.billing.ActiveEmployeeCounter;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Placeholder until the workforce module exists: every company has zero active employees.
 */
@Component
class NoEmployeesYetCounter implements ActiveEmployeeCounter {

    @Override
    public long countActive(UUID companyId) {
        return 0L;
    }
}
