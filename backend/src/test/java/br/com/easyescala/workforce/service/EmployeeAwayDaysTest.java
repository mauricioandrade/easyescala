package br.com.easyescala.workforce.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.workforce.AwayReason;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeAwayDaysTest {

    private static final LocalDate ADMISSION = LocalDate.parse("2027-02-02");
    private static final UUID PISTA = UUID.randomUUID();
    private static final UUID CAIXA = UUID.randomUUID();

    @Test
    void shouldExplainEachDayAwayFromTheDepartment() {
        var employments = List.of(new EmploymentPeriod(ADMISSION, ADMISSION.plusDays(1)),
                new EmploymentPeriod(ADMISSION.plusDays(3), null));
        var postings = List.of(new Posting(UUID.randomUUID(), PISTA, ADMISSION),
                new Posting(UUID.randomUUID(), CAIXA, ADMISSION.plusDays(4)));
        var timeline = new EmployeeTimeline(employments, postings, ADMISSION);
        var dates = ADMISSION.minusDays(1).datesUntil(ADMISSION.plusDays(5)).toList();

        var awayDays = timeline.awayDays(PISTA, dates);

        assertThat(awayDays).containsOnly(Map.entry(ADMISSION.minusDays(1), AwayReason.BEFORE_ADMISSION),
                Map.entry(ADMISSION.plusDays(2), AwayReason.DISMISSED),
                Map.entry(ADMISSION.plusDays(4), AwayReason.OTHER_DEPARTMENT));
    }
}
