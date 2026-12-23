package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.workforce.data.EmploymentChange;
import br.com.easyescala.workforce.data.EmploymentRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EmploymentAccessJob {

    private static final Logger log = LoggerFactory.getLogger(EmploymentAccessJob.class);
    private static final int CATCH_UP_DAYS = 7;

    private final EmploymentRepository employments;
    private final EmploymentAccessProcessor processor;
    private final Clock clock;

    EmploymentAccessJob(EmploymentRepository employments, EmploymentAccessProcessor processor, Clock clock) {
        this.employments = employments;
        this.processor = processor;
        this.clock = clock;
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "${easyescala.zone}")
    public void run() {
        var today = LocalDate.now(clock);
        var from = today.minusDays(CATCH_UP_DAYS);
        TenantContext.runAsSystem(() -> {
            employments.findDismissedBetween(from, today.minusDays(1)).forEach(safely(processor::revokeIfGone));
            employments.findAdmittedBetween(from, today).forEach(safely(processor::restoreIfBack));
        });
    }

    private static Consumer<EmploymentChange> safely(Consumer<EmploymentChange> action) {
        return change -> {
            try {
                action.accept(change);
            } catch (RuntimeException e) {
                log.error("Employment access update failed for employee {}", change.employeeId(), e);
            }
        };
    }
}
