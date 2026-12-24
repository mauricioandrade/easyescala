package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SundayOffRuleTest {

    private static final String THREE_SUNDAYS = "2027-02-07 2027-02-14 2027-02-21";
    private static final String FOUR_SUNDAYS = THREE_SUNDAYS + " 2027-02-28";

    private final SundayOffRule rule = new SundayOffRule();

    @ParameterizedTest(name = "comércio, domingos {0}: {1} avisos graves")
    @CsvSource({
        "2027-02-07 2027-02-14, 0",
        "2027-02-07 2027-02-14 2027-02-28, 0",
        THREE_SUNDAYS + ", 1",
        FOUR_SUNDAYS + ", 1",
        "2027-01-31 2027-02-07 2027-02-14, 1"})
    void shouldWarnCommerceAfterThreeSundaysInARow(String sundays, int expected) {
        var context = ContextBuilder.of(workOn(sundays)).commerce().build();

        assertThat(rule.check(context)).extracting(Violation::severity).hasSize(expected)
                .allMatch(Severity.LEGAL_WARNING::equals);
    }

    @ParameterizedTest(name = "outras empresas, domingos {0}: {1} atenções")
    @CsvSource({THREE_SUNDAYS + ", 0", FOUR_SUNDAYS + ", 1"})
    void shouldOnlyAdviseOtherCompaniesAfterFourSundaysInARow(String sundays, int expected) {
        var context = ContextBuilder.of(workOn(sundays)).build();

        assertThat(rule.check(context)).extracting(Violation::severity).hasSize(expected)
                .allMatch(Severity.ADVISORY::equals);
    }

    @Test
    void shouldOnlyAdviseWhenEmployeeFollowsTwelveByThirtySix() {
        var context = ContextBuilder.of(workOn(THREE_SUNDAYS)).commerce().twelveByThirtySix(ANA).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation.severity()).isEqualTo(Severity.ADVISORY);
        assertThat(violation.facts()).containsEntry("sundaysWorked", 3).containsEntry("maxWeeks", 3);
    }

    private static List<DayAssignment> workOn(String dates) {
        return Arrays.stream(dates.split(" ")).map(date -> work(ANA, date, "06:00", "13:00")).toList();
    }
}
