package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.AccessScope;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeTimelineTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
    private static final UUID PISTA = UUID.randomUUID();
    private static final UUID CAIXA = UUID.randomUUID();

    @Test
    void shouldBeActiveWhenAdmittedToday() {
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY, null)), postingIn(PISTA, TODAY));

        assertThat(timeline.status()).isEqualTo(EmployeeStatus.ACTIVE);
    }

    @Test
    void shouldBeFutureAdmissionWhenAdmittedTomorrow() {
        var tomorrow = TODAY.plusDays(1);

        var timeline = timeline(List.of(new EmploymentPeriod(tomorrow, null)), postingIn(PISTA, tomorrow));

        assertThat(timeline.status()).isEqualTo(EmployeeStatus.FUTURE_ADMISSION);
        assertThat(timeline.currentPosting().departmentId()).isEqualTo(PISTA);
    }

    @Test
    void shouldStayActiveOnDismissalDayAndShowScheduledDismissal() {
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY.minusYears(1), TODAY)),
                postingIn(PISTA, TODAY.minusYears(1)));

        assertThat(timeline.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(timeline.scheduledDismissalDate()).contains(TODAY);
    }

    @Test
    void shouldBeDismissedTheDayAfterDismissal() {
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY.minusYears(1), TODAY.minusDays(1))),
                postingIn(PISTA, TODAY.minusYears(1)));

        assertThat(timeline.status()).isEqualTo(EmployeeStatus.DISMISSED);
        assertThat(timeline.scheduledDismissalDate()).isEmpty();
    }

    @Test
    void shouldKeepCurrentDepartmentAndExposePendingTransfer() {
        var postings = List.of(new Posting(UUID.randomUUID(), PISTA, TODAY.minusMonths(2)),
                new Posting(UUID.randomUUID(), CAIXA, TODAY.plusDays(10)));

        var timeline = new EmployeeTimeline(List.of(new EmploymentPeriod(TODAY.minusMonths(2), null)), postings, TODAY);

        assertThat(timeline.currentPosting().departmentId()).isEqualTo(PISTA);
        assertThat(timeline.pendingPosting()).map(Posting::departmentId).contains(CAIXA);
    }

    @Test
    void shouldLetDestinationManagerReadButNotWriteDuringPendingTransfer() {
        var postings = List.of(new Posting(UUID.randomUUID(), PISTA, TODAY.minusMonths(2)),
                new Posting(UUID.randomUUID(), CAIXA, TODAY.plusDays(10)));
        var timeline = new EmployeeTimeline(List.of(new EmploymentPeriod(TODAY.minusMonths(2), null)), postings, TODAY);
        var destinationManager = AccessScope.manager(UUID.randomUUID(), UUID.randomUUID(), Set.of(CAIXA));

        var readable = timeline.isReadableBy(destinationManager);
        var writable = timeline.isWritableBy(destinationManager);

        assertThat(readable).isTrue();
        assertThat(writable).isFalse();
    }

    @Test
    void shouldUseLatestEmploymentAfterReadmission() {
        var employments = List.of(new EmploymentPeriod(TODAY.plusDays(5), null),
                new EmploymentPeriod(TODAY.minusYears(2), TODAY.minusYears(1)));

        var timeline = timeline(employments, postingIn(PISTA, TODAY.minusYears(2)));

        assertThat(timeline.status()).isEqualTo(EmployeeStatus.FUTURE_ADMISSION);
        assertThat(timeline.isActiveOn(TODAY.minusYears(1).minusDays(1))).isTrue();
        assertThat(timeline.isActiveOn(TODAY)).isFalse();
    }

    private static EmployeeTimeline timeline(List<EmploymentPeriod> employments, List<Posting> postings) {
        return new EmployeeTimeline(employments, postings, TODAY);
    }

    private static List<Posting> postingIn(UUID departmentId, LocalDate startDate) {
        return List.of(new Posting(UUID.randomUUID(), departmentId, startDate));
    }
}
