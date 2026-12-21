package br.com.easyescala.billing.service;

import br.com.easyescala.billing.TrialMilestone;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

final class TrialSchedule {

    private static final int D7_DAYS = 7;
    private static final int D1_DAYS = 1;

    private TrialSchedule() {
    }

    static long daysLeft(LocalDate today, LocalDate trialEndsOn) {
        return ChronoUnit.DAYS.between(today, trialEndsOn);
    }

    static Optional<TrialMilestone> dueMilestone(LocalDate today, LocalDate trialEndsOn) {
        var left = daysLeft(today, trialEndsOn);
        if (left < 0) {
            return Optional.empty();
        }
        if (left <= D1_DAYS) {
            return Optional.of(TrialMilestone.D1);
        }
        return left <= D7_DAYS ? Optional.of(TrialMilestone.D7) : Optional.empty();
    }

    static boolean shouldSuspend(LocalDate today, LocalDate trialEndsOn) {
        return today.isAfter(trialEndsOn);
    }
}
