package br.com.easyescala.billing;

import java.time.LocalDate;
import java.util.UUID;

public record TrialMilestoneReached(UUID companyId, TrialMilestone milestone, LocalDate trialEndsOn) {
}
