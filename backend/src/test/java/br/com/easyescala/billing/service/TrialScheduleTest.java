package br.com.easyescala.billing.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.billing.TrialMilestone;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrialScheduleTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate TRIAL_ENDS_ON = LocalDate.of(2027, 1, 20);

    @ParameterizedTest
    @CsvSource(nullValues = "NONE", value = {
        "2027-01-12, NONE",
        "2027-01-13, D7",
        "2027-01-18, D7",
        "2027-01-19, D1",
        "2027-01-20, D1",
        "2027-01-21, NONE"
    })
    void shouldFindDueMilestoneByDaysLeft(LocalDate today, TrialMilestone expected) {
        var milestone = TrialSchedule.dueMilestone(today, TRIAL_ENDS_ON);

        assertThat(milestone.orElse(null)).isEqualTo(expected);
    }

    @Test
    void shouldSuspendOnlyOnTheDayAfterTrialEnds() {
        assertThat(TrialSchedule.shouldSuspend(TRIAL_ENDS_ON, TRIAL_ENDS_ON)).isFalse();
        assertThat(TrialSchedule.shouldSuspend(TRIAL_ENDS_ON.plusDays(1), TRIAL_ENDS_ON)).isTrue();
    }

    @Test
    void shouldUseSaoPauloDateAroundMidnight() {
        var lastMinute = Clock.fixed(ZonedDateTime.of(2027, 1, 20, 23, 59, 0, 0, SAO_PAULO).toInstant(), SAO_PAULO);
        var midnight = Clock.fixed(ZonedDateTime.of(2027, 1, 21, 0, 0, 0, 0, SAO_PAULO).toInstant(), SAO_PAULO);

        var beforeMidnight = TrialSchedule.shouldSuspend(LocalDate.now(lastMinute), TRIAL_ENDS_ON);
        var afterMidnight = TrialSchedule.shouldSuspend(LocalDate.now(midnight), TRIAL_ENDS_ON);

        assertThat(beforeMidnight).isFalse();
        assertThat(afterMidnight).isTrue();
        assertThat(TrialSchedule.daysLeft(LocalDate.now(lastMinute), TRIAL_ENDS_ON)).isZero();
    }
}
