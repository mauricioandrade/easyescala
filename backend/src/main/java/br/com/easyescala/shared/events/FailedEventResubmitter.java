package br.com.easyescala.shared.events;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FailedEventResubmitter {

    private final FailedEventPublications failedPublications;
    private final Duration minAge;

    FailedEventResubmitter(FailedEventPublications failedPublications,
            @Value("${easyescala.events.resubmit-min-age}") Duration minAge) {
        this.failedPublications = failedPublications;
        this.minAge = minAge;
    }

    @Scheduled(fixedDelayString = "${easyescala.events.resubmit-interval}")
    void resubmitFailed() {
        resubmitOlderThan(minAge);
    }

    public void resubmitOlderThan(Duration age) {
        failedPublications.resubmit(ResubmissionOptions.defaults().withMinAge(age));
    }
}
