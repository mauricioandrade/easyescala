package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.error.BusinessException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AdmissionDateRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
    private static final UUID PISTA = UUID.randomUUID();
    private static final UUID CAIXA = UUID.randomUUID();

    @Test
    void shouldAcceptEarlierAdmissionWithoutPreviousEmployment() {
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY, null)), List.of(posting(PISTA, TODAY)));

        assertThatCode(() -> AdmissionDateEditor.ensureValid(timeline, TODAY.minusMonths(1)))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectAdmissionOnOrBeforePreviousDismissal() {
        var previous = new EmploymentPeriod(TODAY.minusYears(2), TODAY.minusYears(1));
        var timeline = timeline(List.of(previous, new EmploymentPeriod(TODAY, null)), List.of(posting(PISTA, TODAY)));

        assertThatThrownBy(() -> AdmissionDateEditor.ensureValid(timeline, TODAY.minusYears(1)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("admissão");
    }

    @Test
    void shouldRejectAdmissionAfterDismissalOfSameEmployment() {
        var current = new EmploymentPeriod(TODAY.minusMonths(6), TODAY.minusMonths(1));
        var timeline = timeline(List.of(current), List.of(posting(PISTA, TODAY.minusMonths(6))));

        assertThatThrownBy(() -> AdmissionDateEditor.ensureValid(timeline, TODAY.minusDays(20)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldRejectAdmissionOnTransferDate() {
        var postings = List.of(posting(PISTA, TODAY), posting(CAIXA, TODAY.plusDays(5)));
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY, null)), postings);

        assertThatThrownBy(() -> AdmissionDateEditor.ensureValid(timeline, TODAY.plusDays(5)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldAcceptLaterAdmissionBeforeTransfer() {
        var postings = List.of(posting(PISTA, TODAY), posting(CAIXA, TODAY.plusDays(5)));
        var timeline = timeline(List.of(new EmploymentPeriod(TODAY, null)), postings);

        assertThatCode(() -> AdmissionDateEditor.ensureValid(timeline, TODAY.plusDays(4))).doesNotThrowAnyException();
    }

    private static EmployeeTimeline timeline(List<EmploymentPeriod> employments, List<Posting> postings) {
        return new EmployeeTimeline(employments, postings, TODAY);
    }

    private static Posting posting(UUID departmentId, LocalDate start) {
        return new Posting(UUID.randomUUID(), departmentId, start);
    }
}
