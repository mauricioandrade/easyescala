package br.com.easyescala.scheduling.domain.rule;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.day;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.off;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.work;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.scheduling.domain.ContextBuilder;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.RuleCode;
import br.com.easyescala.scheduling.domain.Severity;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BlockingRulesTest {

    @ParameterizedTest(name = "dia 10 {0}-{1}, dia 11 a partir de {2}: sobrepõe? {3}")
    @CsvSource({"22:00, 06:00, 05:00, true", "22:00, 06:00, 06:00, false", "06:00, 13:00, 05:00, false"})
    void shouldBlockOverlapWhenShiftCrossingMidnightRunsIntoNextShift(String start, String end, String next,
            boolean overlaps) {
        var context = ContextBuilder.of(work(ANA, "2027-02-10", start, end),
                work(ANA, "2027-02-11", next, "13:00")).build();

        var violations = new OverlapRule().check(context);

        assertThat(violations).hasSize(overlaps ? 1 : 0);
        assertThat(violations).allSatisfy(violation -> assertThat(violation.severity()).isEqualTo(Severity.BLOCKING));
    }

    @Test
    void shouldIgnoreOverlapEntirelyBeforeTheMonth() {
        var context = ContextBuilder.of(work(ANA, "2027-01-28", "22:00", "06:00"),
                work(ANA, "2027-01-29", "05:00", "13:00")).build();

        assertThat(new OverlapRule().check(context)).isEmpty();
    }

    @Test
    void shouldBlockWorkAfterDismissalButNotDayOff() {
        var employed = LocalDate.parse("2027-02-01").datesUntil(LocalDate.parse("2027-02-21"));
        var context = ContextBuilder.of(work(ANA, "2027-02-20", "06:00", "13:00"),
                work(ANA, "2027-02-22", "06:00", "13:00"), off(ANA, "2027-02-23", DayKind.REST))
                .allowedOnly(ANA, employed.collect(Collectors.toSet())).build();

        var violations = new OutsideEmploymentRule().check(context);

        assertThat(violations).singleElement().satisfies(violation -> {
            assertThat(violation.code()).isEqualTo(RuleCode.OUTSIDE_EMPLOYMENT);
            assertThat(violation.dates()).containsExactly(LocalDate.parse("2027-02-22"));
        });
    }

    @Test
    void shouldBlockWorkWhenDayWasVacationButAllowItWhenDayWasRest() {
        var context = ContextBuilder.of(work(ANA, "2027-02-10", "06:00", "13:00"),
                work(ANA, "2027-02-11", "06:00", "13:00"))
                .prior(day(ANA, "2027-02-10"), DayKind.VACATION)
                .prior(day(ANA, "2027-02-11"), DayKind.REST).build();

        var violations = new WorkOnAbsenceRule().check(context);

        assertThat(violations).singleElement().satisfies(violation -> {
            assertThat(violation.dates()).containsExactly(LocalDate.parse("2027-02-10"));
            assertThat(violation.facts()).containsEntry("absence", "VACATION");
        });
        assertThat(Set.of(violations.getFirst().key())).hasSize(1);
    }
}
