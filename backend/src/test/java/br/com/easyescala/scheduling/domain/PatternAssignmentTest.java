package br.com.easyescala.scheduling.domain;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.BRUNO;
import static br.com.easyescala.scheduling.domain.ScheduleFixtures.MORNING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PatternAssignmentTest {

    private static final UUID AFTERNOON = UUID.fromString("00000000-0000-0000-0000-0000000000a2");
    private static final LocalDate SATURDAY = LocalDate.parse("2027-01-02");
    private static final SchedulePattern FOURTEEN_DAYS = pattern("TMMMMMMMTTTTTT");

    @ParameterizedTest(name = "{0} é a posição {1}")
    @CsvSource({"2027-01-02, 0", "2027-01-03, 1", "2027-01-15, 13", "2027-01-16, 0", "2027-02-28, 1",
        "2027-01-01, 13", "2026-12-19, 0", "2026-12-18, 13"})
    void shouldFindCyclePositionBeforeAndAfterTheAnchor(LocalDate date, int position) {
        var assignment = assign(ANA, new PositionOverride(position, PatternPosition.rest()));

        assertThat(assignment.positionOn(date).isRest()).isTrue();
        assertThat(assignment.positionOn(date.plusDays(1)).isRest()).isFalse();
    }

    @Test
    void shouldFollowTheFourteenDayCycleAnchoredOnSaturday() {
        var assignment = assign(ANA);

        var firstWeekend = List.of(assignment.positionOn(SATURDAY), assignment.positionOn(SATURDAY.plusDays(1)));
        var secondWeekend = List.of(assignment.positionOn(SATURDAY.plusDays(7)),
                assignment.positionOn(SATURDAY.plusDays(8)));

        assertThat(firstWeekend).extracting(PatternPosition::shiftId).containsExactly(AFTERNOON, MORNING);
        assertThat(secondWeekend).extracting(PatternPosition::shiftId).containsExactly(MORNING, AFTERNOON);
    }

    @Test
    void shouldChangePositionOnlyForTheEmployeeWithTheOverride() {
        var adjusted = assign(ANA, new PositionOverride(4, PatternPosition.rest()));
        var untouched = assign(BRUNO);

        assertThat(adjusted.positionOn(SATURDAY.plusDays(4)).isRest()).isTrue();
        assertThat(untouched.positionOn(SATURDAY.plusDays(4)).shiftId()).isEqualTo(MORNING);
    }

    @ParameterizedTest
    @CsvSource({"-1", "14"})
    void shouldRefuseOverrideOutsideTheCycle(int position) {
        var override = new PositionOverride(position, PatternPosition.rest());

        assertThatThrownBy(() -> assign(ANA, override)).isInstanceOfSatisfying(ScheduleDataException.class,
                refused -> assertThat(refused.type()).isEqualTo("position-out-of-range"));
    }

    @Test
    void shouldRefuseTwoOverridesOfTheSamePosition() {
        var override = new PositionOverride(3, PatternPosition.rest());

        assertThatThrownBy(() -> assign(ANA, override, override)).isInstanceOf(ScheduleDataException.class);
    }

    @Test
    void shouldBeValidFromFirstToLastDay() {
        var validity = new Validity(SATURDAY, SATURDAY.plusDays(6));

        assertThat(validity.contains(SATURDAY.minusDays(1))).isFalse();
        assertThat(validity.contains(SATURDAY)).isTrue();
        assertThat(validity.contains(SATURDAY.plusDays(6))).isTrue();
        assertThat(validity.contains(SATURDAY.plusDays(7))).isFalse();
    }

    private static PatternAssignment assign(UUID employeeId, PositionOverride... overrides) {
        return new PatternAssignment(UUID.randomUUID(), employeeId, FOURTEEN_DAYS, SATURDAY,
                Validity.startingOn(SATURDAY), List.of(overrides));
    }

    private static SchedulePattern pattern(String days) {
        var positions = Arrays.stream(days.split(""))
                .map(day -> new PatternPosition("M".equals(day) ? MORNING : AFTERNOON)).toList();
        return SchedulePattern.create(new PatternDefinition("Frentistas", false, positions));
    }
}
