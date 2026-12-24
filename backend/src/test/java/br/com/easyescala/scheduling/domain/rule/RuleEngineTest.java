package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.KnownWarning;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import br.com.easyescala.scheduling.domain.Violation;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RuleEngineTest {

    private static final LocalDate DAY = LocalDate.parse("2027-02-07");

    @Test
    void shouldMarkKnownOnlyForEmployeesOfTheKnownWarning() {
        var engine = new RuleEngine(List.of(context -> List.of(warning(ANA), warning(BRUNO))));
        var context = ContextBuilder.of().known(new KnownWarning(UUID.randomUUID(), RuleCode.INTER_SHIFT_REST,
                Set.of(ANA))).build();

        var violations = engine.validate(context);

        assertThat(violations).extracting(Violation::employeeId, Violation::known)
                .containsExactly(tuple(ANA, true),
                        tuple(BRUNO, false));
    }

    @Test
    void shouldNeverMarkCoverageAsKnown() {
        var coverage = new Violation(RuleCode.COVERAGE, Severity.ADVISORY, null, List.of(DAY), Map.of(), null, false);
        var engine = new RuleEngine(List.of(context -> List.of(coverage)));
        var context = ContextBuilder.of().known(new KnownWarning(UUID.randomUUID(), RuleCode.COVERAGE, Set.of(ANA)))
                .build();

        var violations = engine.validate(context);

        assertThat(violations).singleElement().satisfies(violation -> assertThat(violation.known()).isFalse());
    }

    @Test
    void shouldKeepSameKeyWhenViolationIsRecalculated() {
        var first = warning(ANA);
        var again = warning(ANA);

        assertThat(first.key()).isEqualTo(again.key()).isNotEqualTo(warning(BRUNO).key());
    }

    private static Violation warning(UUID employeeId) {
        return new Violation(RuleCode.INTER_SHIFT_REST, Severity.LEGAL_WARNING, employeeId, List.of(DAY),
                Map.of("restMinutes", 540), "CLT art. 66", false);
    }
}
