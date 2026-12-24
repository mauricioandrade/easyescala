package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.CoverageRequirement;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoverageRuleTest {

    private static final String SUNDAY = "2027-02-07";

    private final CoverageRule rule = new CoverageRule();

    @Test
    void shouldAdviseHowManyAreMissingWhenSundayIsBelowMinimum() {
        var context = ContextBuilder.of(work(ANA, SUNDAY, "06:00", "13:00"))
                .coverage(new CoverageRequirement(MORNING, 0, 0, 2, 0)).build();

        var violation = rule.check(context).getFirst();

        assertThat(violation).extracting(Violation::code, Violation::severity, Violation::employeeId)
                .containsExactly(RuleCode.COVERAGE, Severity.ADVISORY, null);
        assertThat(violation.dates()).containsExactly(LocalDate.parse(SUNDAY));
        assertThat(violation.facts()).containsEntry("missing", 1).containsEntry("scheduled", 1)
                .containsEntry("required", 2).containsEntry("shiftId", MORNING.toString());
    }

    @Test
    void shouldAcceptDayWithTheExactMinimum() {
        var context = ContextBuilder.of(work(ANA, SUNDAY, "06:00", "13:00"), work(BRUNO, SUNDAY, "06:00", "13:00"))
                .coverage(new CoverageRequirement(MORNING, 0, 0, 2, 0)).build();

        assertThat(rule.check(context)).extracting(violation -> violation.dates().getFirst())
                .doesNotContain(LocalDate.parse(SUNDAY)).hasSize(3);
    }

    @ParameterizedTest(name = "mínimos {0}/{1}/{2}/{3} em fevereiro com 1 feriado: {4} dias descobertos")
    @CsvSource({"1, 0, 0, 0, 19", "0, 1, 0, 0, 4", "0, 0, 1, 0, 4", "0, 0, 0, 1, 1"})
    void shouldUseTheMinimumOfTheKindOfDay(int weekday, int saturday, int sunday, int holiday, int uncovered) {
        var context = ContextBuilder.of().holiday("2027-02-10")
                .coverage(new CoverageRequirement(MORNING, weekday, saturday, sunday, holiday)).build();

        assertThat(rule.check(context)).hasSize(uncovered);
    }

    @Test
    void shouldGiveEachShiftOfTheSameDayItsOwnKey() {
        var context = ContextBuilder.of().holiday(SUNDAY).coverage(new CoverageRequirement(MORNING, 0, 0, 0, 1),
                new CoverageRequirement(UUID.randomUUID(), 0, 0, 0, 1)).build();

        assertThat(rule.check(context)).extracting(Violation::key).hasSize(2).doesNotHaveDuplicates();
    }
}
