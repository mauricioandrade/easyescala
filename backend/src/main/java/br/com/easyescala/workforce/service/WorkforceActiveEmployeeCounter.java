package br.com.easyescala.workforce.service;

import br.com.easyescala.billing.ActiveEmployeeCounter;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class WorkforceActiveEmployeeCounter implements ActiveEmployeeCounter {

    private final EmploymentRepository employments;
    private final Clock clock;

    WorkforceActiveEmployeeCounter(EmploymentRepository employments, Clock clock) {
        this.employments = employments;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActive(UUID companyId) {
        return employments.countActiveOn(companyId, LocalDate.now(clock));
    }
}
