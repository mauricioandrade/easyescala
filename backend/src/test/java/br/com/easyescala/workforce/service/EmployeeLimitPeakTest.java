package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class EmployeeLimitPeakTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);

    @Test
    void shouldCountEmployeesActiveOnAdmissionDate() {
        var others = Collections.nCopies(9, new EmploymentPeriod(TODAY.minusYears(1), null));

        var peak = EmployeeLimit.peakDuring(new EmploymentPeriod(TODAY, null), others);

        assertThat(peak).isEqualTo(9);
    }

    @Test
    void shouldCountFutureAdmissionThatHappensAfterCandidateStarts() {
        var others = Stream.concat(Collections.nCopies(9, new EmploymentPeriod(TODAY, null)).stream(),
                Stream.of(new EmploymentPeriod(TODAY.plusDays(5), null))).toList();

        var peak = EmployeeLimit.peakDuring(new EmploymentPeriod(TODAY.plusDays(10), null), others);

        assertThat(peak).isEqualTo(10);
    }

    @Test
    void shouldCountFutureAdmissionAfterCandidateWhenCandidateStartsFirst() {
        var others = List.of(new EmploymentPeriod(TODAY, null), new EmploymentPeriod(TODAY.plusDays(30), null));

        var peak = EmployeeLimit.peakDuring(new EmploymentPeriod(TODAY.plusDays(1), null), others);

        assertThat(peak).isEqualTo(2);
    }

    @Test
    void shouldFreeSeatAfterScheduledDismissal() {
        var others = List.of(new EmploymentPeriod(TODAY.minusYears(1), TODAY.plusDays(4)),
                new EmploymentPeriod(TODAY.minusYears(1), null));

        var peak = EmployeeLimit.peakDuring(new EmploymentPeriod(TODAY.plusDays(5), null), others);

        assertThat(peak).isEqualTo(1);
    }

    @Test
    void shouldIgnoreAdmissionsAfterCandidateDismissal() {
        var others = List.of(new EmploymentPeriod(TODAY.plusDays(20), null));

        var peak = EmployeeLimit.peakDuring(new EmploymentPeriod(TODAY.minusYears(1), TODAY.plusDays(10)), others);

        assertThat(peak).isZero();
    }
}
