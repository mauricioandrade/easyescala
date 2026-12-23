package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.CARLA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.workWithBreakAt;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BreakCoverageRuleTest {

    private static final String WEDNESDAY = "2027-02-10";

    private final BreakCoverageRule rule = new BreakCoverageRule();

    @Test
    void shouldAdviseWhenBothPeopleTakeTheBreakAtTheSameTime() {
        var context = ContextBuilder.of(workWithBreakAt(ANA, WEDNESDAY, "09:00"),
                workWithBreakAt(BRUNO, WEDNESDAY, "09:00")).coverage(weekdays(2)).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation).extracting(Violation::code, Violation::severity, Violation::employeeId)
                .containsExactly(RuleCode.BREAK_COVERAGE, Severity.ADVISORY, null);
        assertThat(violation.facts()).containsEntry("time", "2027-02-10T09:00").containsEntry("working", 0)
                .containsEntry("required", 2).containsEntry("shiftId", MORNING.toString());
    }

    @ParameterizedTest(name = "cafés {0}, {1} e {2} com mínimo {3}: {4} horários descobertos")
    @CsvSource({
        "08:00, 09:00, 10:00, 2, 0",
        "09:00, 09:00, 10:00, 2, 1",
        "08:00, 08:30, 10:00, 2, 1",
        "08:00, 09:00, 10:00, 3, 3",
        "09:00, 09:00, 09:00, 0, 0"})
    void shouldCheckHowManyKeepWorkingAtEachBreakTime(String ana, String bruno, String carla, int minimum,
            int uncovered) {
        var context = ContextBuilder.of(workWithBreakAt(ANA, WEDNESDAY, ana),
                workWithBreakAt(BRUNO, WEDNESDAY, bruno), workWithBreakAt(CARLA, WEDNESDAY, carla))
                .coverage(weekdays(minimum)).build();

        assertThat(rule.check(context)).hasSize(uncovered);
    }

    private static CoverageRequirement weekdays(int minimum) {
        return new CoverageRequirement(MORNING, minimum, 0, 0, 0);
    }
}
