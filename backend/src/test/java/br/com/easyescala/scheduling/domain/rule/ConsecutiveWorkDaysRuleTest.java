package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.days;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Violation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConsecutiveWorkDaysRuleTest {

    private final ConsecutiveWorkDaysRule rule = new ConsecutiveWorkDaysRule();

    @ParameterizedTest(name = "{0}: {1} a partir de {2} = {3} avisos")
    @CsvSource({
        "2027-02, MMMMMM-, 2027-02-08, 0",
        "2027-02, MMMMMMM, 2027-02-08, 1",
        "2027-02, MMMMMMM-MMMMMMM, 2027-02-08, 2",
        "2027-02, MMM-MMMM, 2027-02-08, 0",
        "2027-02, MMMMMMM, 2027-01-29, 1",
        "2027-02, MMMMMM-, 2027-01-29, 0",
        "2027-02, MMMMMM, 2027-01-26, 0",
        "2027-02, MMMMMMM, 2027-02-22, 1",
        "2027-04, MMMMMMM, 2027-04-24, 1",
        "2027-01, MMMMMMM, 2027-01-25, 1"})
    void shouldWarnWhenMoreThanSixDaysAreWorkedInARow(String month, String pattern, String from, int expected) {
        var context = ContextBuilder.of(days(ANA, from, pattern)).month(month).build();

        assertThat(rule.check(context)).extracting(Violation::code)
                .hasSize(expected).allMatch(RuleCode.CONSECUTIVE_WORK_DAYS::equals);
    }

    @Test
    void shouldReportWholeRunIncludingDaysOfThePreviousMonth() {
        var context = ContextBuilder.of(days(ANA, "2027-01-27", "MMMMMMMMM")).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation.dates()).hasSize(9);
        assertThat(violation.facts()).containsEntry("workDays", 9).containsEntry("maxWorkDays", 6)
                .containsEntry("from", "2027-01-27").containsEntry("to", "2027-02-04");
    }
}
