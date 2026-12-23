package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class InterShiftRestRuleTest {

    private final InterShiftRestRule rule = new InterShiftRestRule();

    @ParameterizedTest(name = "{0} {1}-{2} e {3} às {4}: {5} avisos")
    @CsvSource({
        "2027-02-06, 13:00, 21:00, 2027-02-07, 06:00, 1",
        "2027-02-06, 13:00, 21:00, 2027-02-07, 08:00, 0",
        "2027-02-06, 13:00, 21:00, 2027-02-07, 07:59, 1",
        "2027-02-10, 22:00, 06:00, 2027-02-11, 16:00, 1",
        "2027-02-10, 22:00, 06:00, 2027-02-11, 17:00, 0",
        "2027-02-10, 22:00, 06:00, 2027-02-11, 05:00, 0",
        "2027-02-10, 13:00, 21:00, 2027-02-12, 05:00, 0",
        "2027-01-31, 13:00, 21:00, 2027-02-01, 05:00, 1",
        "2027-01-30, 13:00, 21:00, 2027-01-31, 05:00, 0"})
    void shouldWarnWhenRestIsBelowElevenHours(String day, String start, String end, String nextDay, String nextStart,
            int expected) {
        var context = ContextBuilder.of(work(ANA, day, start, end), work(ANA, nextDay, nextStart, "18:30")).build();

        assertThat(rule.check(context)).hasSize(expected);
    }

    @Test
    void shouldExplainRestWithFactsAndSource() {
        var context = ContextBuilder.of(work(ANA, "2027-02-06", "13:00", "21:00"),
                work(ANA, "2027-02-07", "06:00", "13:00")).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation).extracting(Violation::code, Violation::severity, Violation::legalSource)
                .containsExactly(RuleCode.INTER_SHIFT_REST, Severity.LEGAL_WARNING, "CLT art. 66");
        assertThat(violation.dates()).containsExactly(LocalDate.parse("2027-02-06"), LocalDate.parse("2027-02-07"));
        assertThat(violation.facts()).containsEntry("restMinutes", 540L).containsEntry("requiredMinutes", 660L)
                .containsEntry("previousEnd", "2027-02-06T21:00").containsEntry("nextStart", "2027-02-07T06:00");
    }

    @Test
    void shouldNotMixShiftsOfDifferentEmployees() {
        var context = ContextBuilder.of(work(ANA, "2027-02-06", "13:00", "21:00"),
                work(BRUNO, "2027-02-07", "06:00", "13:00")).build();

        assertThat(rule.check(context)).isEmpty();
    }
}
