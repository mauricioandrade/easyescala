package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.shared.error.BusinessException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TransferRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
    private static final UUID PISTA = UUID.randomUUID();
    private static final UUID CAIXA = UUID.randomUUID();

    @Test
    void shouldRejectTransferBeforeFutureAdmission() {
        var timeline = admittedOn(TODAY.plusDays(10), null);

        assertThatThrownBy(() -> TransferRules.ensureAllowed(timeline, transfer(TODAY.plusDays(5))))
                .isInstanceOf(BusinessException.class)
                .extracting(error -> ((BusinessException) error).type()).isEqualTo("transfer-before-admission");
    }

    @Test
    void shouldRejectTransferAfterScheduledDismissal() {
        var timeline = admittedOn(TODAY.minusYears(1), TODAY.plusDays(3));

        assertThatThrownBy(() -> TransferRules.ensureAllowed(timeline, transfer(TODAY.plusDays(4))))
                .extracting(error -> ((BusinessException) error).type()).isEqualTo("employee-dismissed");
    }

    @Test
    void shouldAcceptTransferOnScheduledDismissalDate() {
        var timeline = admittedOn(TODAY.minusYears(1), TODAY.plusDays(3));

        assertThatCode(() -> TransferRules.ensureAllowed(timeline, transfer(TODAY.plusDays(3))))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldReplaceCurrentPostingWhenStartMatchesIt() {
        var timeline = admittedOn(TODAY.plusDays(10), null);

        assertThat(TransferRules.replacesCurrent(timeline, TODAY.plusDays(10))).isTrue();
    }

    private static EmployeeTimeline admittedOn(LocalDate admission, LocalDate dismissal) {
        return new EmployeeTimeline(List.of(new EmploymentPeriod(admission, dismissal)),
                List.of(new Posting(UUID.randomUUID(), PISTA, admission)), TODAY);
    }

    private static Transfer transfer(LocalDate start) {
        return new Transfer(CAIXA, start, 0);
    }
}
