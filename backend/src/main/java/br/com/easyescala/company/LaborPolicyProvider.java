package br.com.easyescala.company;

import br.com.easyescala.company.data.LaborPolicy;
import br.com.easyescala.company.data.LaborPolicyRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Legal labor parameters in force on a given date. Limits always come from here, never from constants.
 */
@Service
@Transactional(readOnly = true)
public class LaborPolicyProvider {

    private final LaborPolicyRepository policies;

    LaborPolicyProvider(LaborPolicyRepository policies) {
        this.policies = policies;
    }

    public LaborPolicyView forDate(LocalDate date) {
        return policies.findInForceOn(date)
                .map(LaborPolicyProvider::toView)
                .orElseThrow(() -> new IllegalStateException("No labor policy in force on " + date));
    }

    private static LaborPolicyView toView(LaborPolicy policy) {
        return new LaborPolicyView(policy.getValidFrom(), policy.getValidTo(), policy.getWeeklyHoursLimit(),
                policy.getLegalSource(), policy.rules());
    }
}
