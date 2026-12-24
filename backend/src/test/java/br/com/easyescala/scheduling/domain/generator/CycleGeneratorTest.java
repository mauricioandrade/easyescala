package br.com.easyescala.scheduling.domain.generator;

import static br.com.easyescala.scheduling.domain.ScheduleFixtures.ANA;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.AFTERNOON;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.SHIFTS;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.dates;
import static br.com.easyescala.scheduling.domain.ShiftFixtures.pattern;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.scheduling.domain.DayAssignment;
import br.com.easyescala.scheduling.domain.DayKind;
import br.com.easyescala.scheduling.domain.PatternAssignment;
import br.com.easyescala.scheduling.domain.PatternPosition;
import br.com.easyescala.scheduling.domain.PositionOverride;
import br.com.easyescala.scheduling.domain.SchedulePattern;
import br.com.easyescala.scheduling.domain.Validity;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class CycleGeneratorTest {

    private static final LocalDate ANCHOR = LocalDate.parse("2027-01-02");
    private static final SchedulePattern FOURTEEN_DAYS = pattern("M-MMM-MTTT-T-T");
    private static final List<LocalDate> FEBRUARY = dates("2027-02-01", "2027-02-28");

    private final CycleGenerator generator = new CycleGenerator(SHIFTS, Set.of(LocalDate.parse("2027-02-10")));

    @Test
    void shouldFollowTheFourteenDayCycleInFebruary() {
        var days = generate(FEBRUARY, assignment(FOURTEEN_DAYS, new Validity(ANCHOR, null)));

        assertThat(codes(days)).isEqualTo("MMM-M" + "TTT-T-T" + "M-MMM-M" + "TTT-T-T" + "M-");
    }

    @Test
    void shouldChangeCycleWhenAssignmentChangesInTheMiddleOfTheMonth() {
        var before = assignment(pattern("M"), new Validity(ANCHOR, LocalDate.parse("2027-02-14")));
        var after = assignment(pattern("T"), Validity.startingOn(LocalDate.parse("2027-02-15")));

        var days = generate(FEBRUARY, after, before);

        assertThat(codes(days)).isEqualTo("M".repeat(14) + "T".repeat(14));
    }

    @Test
    void shouldUseSundayTimesOnSundaysAndHolidays() {
        var days = generate(FEBRUARY, assignment(pattern("M"), Validity.startingOn(ANCHOR)));

        assertThat(days).filteredOn(day -> day.segments().getFirst().start().getHour() == 6)
                .extracting(day -> day.date().getDayOfMonth()).containsExactly(7, 10, 14, 21, 28);
        assertThat(days).allSatisfy(day -> assertThat(day.breakTime().isPlaced()).isFalse());
    }

    @Test
    void shouldLeaveDaysWithoutAssignmentUnsetAndSkipDaysNotAllowed() {
        var startsLater = assignment(pattern("M"), Validity.startingOn(LocalDate.parse("2027-02-17")));

        var days = generate(dates("2027-02-15", "2027-02-18"), startsLater);

        assertThat(days).extracting(DayAssignment::kind)
                .containsExactly(DayKind.UNSET, DayKind.UNSET, DayKind.WORK, DayKind.WORK);
    }

    @Test
    void shouldApplyFixedDayOffOfTheEmployee() {
        var assignment = new PatternAssignment(UUID.randomUUID(), ANA, pattern("MMMMMMM"), ANCHOR,
                Validity.startingOn(ANCHOR), List.of(new PositionOverride(4, PatternPosition.rest())));

        var days = generate(dates("2027-02-01", "2027-02-07"), assignment);

        assertThat(codes(days)).isEqualTo("MM-MMMM");
    }

    @Test
    void shouldFailWhenShiftOfThePatternWasNotLoaded() {
        var plan = new EmployeePlan(ANA, FEBRUARY, List.of(assignment(pattern("M"), Validity.startingOn(ANCHOR))));
        var withoutShifts = new CycleGenerator(Map.of(), Set.of());

        assertThatThrownBy(() -> withoutShifts.generate(plan)).isInstanceOf(IllegalStateException.class);
    }

    private List<DayAssignment> generate(List<LocalDate> allowed, PatternAssignment... assignments) {
        return generator.generate(new EmployeePlan(ANA, allowed, List.of(assignments)));
    }

    private static PatternAssignment assignment(SchedulePattern pattern, Validity validity) {
        return new PatternAssignment(UUID.randomUUID(), ANA, pattern, ANCHOR, validity, List.of());
    }

    private static String codes(List<DayAssignment> days) {
        return days.stream().map(day -> !day.isWork() ? "-" : day.shiftId().equals(AFTERNOON) ? "T" : "M")
                .collect(Collectors.joining());
    }
}
